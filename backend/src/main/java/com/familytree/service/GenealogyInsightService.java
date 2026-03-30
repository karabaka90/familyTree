package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.Person;
import com.familytree.domain.Relationship;
import com.familytree.domain.RelationshipType;
import com.familytree.domain.User;
import com.familytree.dto.ai.GenealogyInsightRequest;
import com.familytree.dto.ai.GenealogyInsightResponse;
import com.familytree.dto.ai.InsightMatchResponse;
import com.familytree.dto.user.UserContactResponse;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.RelationshipRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GenealogyInsightService {

    private static final String SYSTEM_PROMPT = """
            You are a genealogy expert AI.
            Analyze family relationships and detect patterns, missing links, and possible common ancestors.
            Work with incomplete and approximate data.
            Respond with concise bullet points grouped under: Suggestions, MissingLinks, CommonAncestors, DataQuality.
            """;

    private final FamilyTreeRepository familyTreeRepository;
    private final PersonRepository personRepository;
    private final RelationshipRepository relationshipRepository;
    private final AccessControlService accessControlService;
    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    public GenealogyInsightService(
            FamilyTreeRepository familyTreeRepository,
            PersonRepository personRepository,
            RelationshipRepository relationshipRepository,
            AccessControlService accessControlService,
            ObjectProvider<ChatClient.Builder> chatClientBuilderProvider
    ) {
        this.familyTreeRepository = familyTreeRepository;
        this.personRepository = personRepository;
        this.relationshipRepository = relationshipRepository;
        this.accessControlService = accessControlService;
        this.chatClientBuilderProvider = chatClientBuilderProvider;
    }

    @Transactional(readOnly = true)
    public GenealogyInsightResponse insights(User actor, Long treeId, GenealogyInsightRequest req) {
        String lang = normalizeLang(req == null ? null : req.getLanguage());
        FamilyTree tree = familyTreeRepository.findById(treeId)
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        accessControlService.requireView(actor, tree);

        List<Person> persons = personRepository.findByTreeId(treeId);
        List<Relationship> rels = relationshipRepository.findByTreeId(treeId);

        List<String> suggestions = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> common = new ArrayList<>();
        List<String> quality = new ArrayList<>();
        List<InsightMatchResponse> matches = new ArrayList<>();

        Map<UUID, Set<UUID>> parentsOf = new HashMap<>();
        for (Relationship r : rels) {
            if (r.getType() == RelationshipType.PARENT) {
                UUID parent = r.getPerson1().getId();
                UUID child = r.getPerson2().getId();
                parentsOf.computeIfAbsent(child, k -> new HashSet<>()).add(parent);
            }
        }

        for (Person p : persons) {
            Set<UUID> ps = parentsOf.getOrDefault(p.getId(), Set.of());
            if (ps.isEmpty() && persons.size() > 1) {
                missing.add(msgNoParents(lang, p));
            } else if (ps.size() == 1) {
                suggestions.add(msgOneParent(lang, p));
            }
            if (p.getBirthDate() == null && (p.getBirthDateApprox() == null || p.getBirthDateApprox().isBlank())) {
                quality.add(msgNoBirth(lang, p));
            } else if (p.getBirthDate() == null) {
                quality.add(msgApproxBirth(lang, p));
            }
        }

        List<Relationship> marriages = rels.stream()
                .filter(r -> r.getType() == RelationshipType.MARRIAGE)
                .toList();
        for (Relationship m : marriages) {
            if (m.isActive() && m.getStartDate() == null) {
                quality.add(msgMarriageNoDate(lang, m.getPerson1(), m.getPerson2()));
            }
        }

        Set<String> surnames = persons.stream()
                .map(Person::getLastName)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
        if (surnames.size() < persons.size()) {
            suggestions.add("ar".equals(lang)
                    ? "توجد ألقاب متكررة - راجع احتمال وجود إخوة أو أبناء عم غير مربوطين."
                    : "Des noms de famille sont dupliqués - vérifiez les liens manquants (fratrie/cousins).");
        }

        if (req != null && req.getCompareTreeId() != null) {
            FamilyTree other = familyTreeRepository.findById(req.getCompareTreeId())
                    .orElseThrow(() -> new NotFoundException("Compare tree not found"));
            accessControlService.requireView(actor, other);
            List<Person> otherPeople = personRepository.findByTreeId(other.getId());
            Set<String> otherLast = otherPeople.stream().map(Person::getLastName).map(String::trim)
                    .collect(Collectors.toSet());
            for (String ln : surnames) {
                if (otherLast.contains(ln)) {
                    common.add("ar".equals(lang)
                            ? "اسم العائلة \"" + ln + "\" موجود في الشجرتين - قد يشير إلى قرابة محتملة (ليس دليلاً قطعياً)."
                            : "Le nom de famille \"" + ln + "\" apparaît dans les deux arbres - possible lien à vérifier manuellement.");
                }
            }
        }

        matches.addAll(findPotentialMatches(persons, treeId, lang));
        if (!matches.isEmpty()) {
            common.add("ar".equals(lang)
                    ? "تحليل المستوى 1 وجد تطابقات محتملة بين الأشجار. راجع جهات الاتصال للتحقق."
                    : "Le niveau 1 a trouvé des correspondances potentielles inter-arbres. Consultez les contacts pour vérifier.");
        }

        List<UserContactResponse> contactSuggestions = matches.stream()
                .map(m -> UserContactResponse.builder()
                        .id(m.getOwnerUserId())
                        .email(m.getOwnerEmail())
                        .build())
                .collect(Collectors.toMap(
                        UserContactResponse::getId,
                        x -> x,
                        (a, b) -> a
                ))
                .values()
                .stream()
                .toList();

        String narrative = buildAiNarrative(persons, rels, suggestions, missing, common, quality, lang);

        return GenealogyInsightResponse.builder()
                .relationshipSuggestions(suggestions)
                .missingLinks(missing)
                .commonAncestorHints(common)
                .dataQualityNotes(quality)
                .potentialMatches(matches)
                .contactSuggestions(contactSuggestions)
                .aiNarrative(narrative)
                .build();
    }

    private List<InsightMatchResponse> findPotentialMatches(List<Person> currentTreePeople, Long treeId, String lang) {
        List<Person> otherPeople = personRepository.findAllFromOtherTreesFetched(treeId);
        List<InsightMatchResponse> out = new ArrayList<>();

        for (Person a : currentTreePeople) {
            for (Person b : otherPeople) {
                int score = scorePotentialMatch(a, b);
                if (score < 55) {
                    continue;
                }
                String confidence = score >= 80 ? "HIGH" : score >= 65 ? "MEDIUM" : "LOW";
                out.add(InsightMatchResponse.builder()
                        .personLabel(label(a))
                        .otherPersonLabel(label(b))
                        .confidence(confidence)
                        .score(score)
                        .reason(buildReason(a, b, lang))
                        .otherTreeId(b.getTree().getId())
                        .otherTreeName(b.getTree().getName())
                        .ownerUserId(b.getTree().getOwner().getId())
                        .ownerEmail(b.getTree().getOwner().getEmail())
                        .build());
            }
        }
        return out.stream()
                .sorted((x, y) -> Integer.compare(y.getScore(), x.getScore()))
                .limit(30)
                .toList();
    }

    private int scorePotentialMatch(Person a, Person b) {
        int score = 0;
        if (a.getGender() == b.getGender()) {
            score += 15;
        }
        String al = norm(a.getLastName());
        String bl = norm(b.getLastName());
        if (!al.isBlank() && al.equals(bl)) {
            score += 35;
        } else if (!al.isBlank() && !bl.isBlank() && (al.startsWith(bl) || bl.startsWith(al))) {
            score += 15;
        }
        String af = norm(a.getFirstName());
        String bf = norm(b.getFirstName());
        if (!af.isBlank() && af.equals(bf)) {
            score += 20;
        }
        if (a.getBirthDate() != null && b.getBirthDate() != null) {
            if (a.getBirthDate().equals(b.getBirthDate())) {
                score += 25;
            } else if (Math.abs(a.getBirthDate().getYear() - b.getBirthDate().getYear()) <= 1) {
                score += 10;
            }
        }
        if (hasImage(a) && hasImage(b)) {
            score += 10;
        }
        return Math.min(score, 100);
    }

    private String buildReason(Person a, Person b, String lang) {
        List<String> reasons = new ArrayList<>();
        boolean ar = "ar".equals(lang);
        if (a.getGender() == b.getGender()) {
            reasons.add(ar ? "نفس الجنس" : "meme sexe");
        }
        if (norm(a.getLastName()).equals(norm(b.getLastName()))) {
            reasons.add(ar ? "نفس اسم العائلة" : "meme nom de famille");
        }
        if (norm(a.getFirstName()).equals(norm(b.getFirstName()))) {
            reasons.add(ar ? "نفس الاسم" : "meme prenom");
        }
        if (a.getBirthDate() != null && b.getBirthDate() != null) {
            reasons.add(ar ? "تواريخ ميلاد متقاربة" : "dates de naissance proches");
        }
        if (hasImage(a) && hasImage(b)) {
            reasons.add(ar ? "وجود صور شخصية لكليهما" : "photos de profil presentes");
        }
        return String.join(", ", reasons);
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private static boolean hasImage(Person p) {
        return p.getImageUrl() != null && !p.getImageUrl().isBlank();
    }

    private String buildAiNarrative(
            List<Person> persons,
            List<Relationship> rels,
            List<String> suggestions,
            List<String> missing,
            List<String> common,
            List<String> quality,
            String lang
    ) {
        ChatClient.Builder builder;
        try {
            builder = chatClientBuilderProvider.getIfAvailable();
        } catch (Exception e) {
            return "ar".equals(lang)
                    ? "وضع السرد بالذكاء الاصطناعي معطل (لا يوجد ChatModel). تم إرجاع النتائج التحليلية الأساسية."
                    : "Narratif IA désactivé (aucun ChatModel configuré). Les résultats heuristiques sont quand même renvoyés.";
        }
        if (builder == null) {
            return "ar".equals(lang)
                    ? "وضع السرد بالذكاء الاصطناعي غير مفعّل (يلزم إعداد OPENAI_API_KEY)."
                    : "Narratif IA désactivé (configure OPENAI_API_KEY / Spring AI).";
        }
        try {
            String data = """
                    Persons: %d
                    Relationships: %d
                    Heuristic suggestions: %s
                    Missing links: %s
                    Cross-tree hints: %s
                    Data quality: %s
                    """.formatted(
                    persons.size(),
                    rels.size(),
                    String.join("; ", suggestions),
                    String.join("; ", missing),
                    String.join("; ", common),
                    String.join("; ", quality)
            );
            return builder.build()
                    .prompt()
                    .system(withLanguagePrompt(lang))
                    .user(data)
                    .call()
                    .content();
        } catch (Exception e) {
            return "ar".equals(lang)
                    ? "فشل استدعاء الذكاء الاصطناعي: " + e.getMessage()
                    : "Echec de l'appel IA: " + e.getMessage();
        }
    }

    private static String normalizeLang(String language) {
        if (language == null) {
            return "fr";
        }
        String x = language.trim().toLowerCase();
        return "ar".equals(x) ? "ar" : "fr";
    }

    private String withLanguagePrompt(String lang) {
        if ("ar".equals(lang)) {
            return SYSTEM_PROMPT + "\nReturn all output strictly in Arabic.";
        }
        return SYSTEM_PROMPT + "\nReturn all output strictly in French.";
    }

    private String msgNoParents(String lang, Person p) {
        return "ar".equals(lang)
                ? "لا يوجد والدان مسجلان للشخص " + label(p) + " - يُنصح بإضافة روابط أب/أم إن توفرت."
                : "Aucun parent enregistre pour " + label(p) + " - pensez a ajouter les liens PARENT si connus.";
    }

    private String msgOneParent(String lang, Person p) {
        return "ar".equals(lang)
                ? "تم تسجيل والد واحد فقط للشخص " + label(p) + " - قد يكون الوالد الثاني مفقوداً."
                : "Un seul parent est enregistre pour " + label(p) + " - le second parent est peut-etre manquant.";
    }

    private String msgNoBirth(String lang, Person p) {
        return "ar".equals(lang)
                ? "لا توجد تاريخ ولادة أو تقدير تاريخ ولادة للشخص " + label(p) + "."
                : label(p) + " n'a ni date de naissance ni approximation.";
    }

    private String msgApproxBirth(String lang, Person p) {
        return "ar".equals(lang)
                ? "الشخص " + label(p) + " لديه تاريخ ولادة تقريبي فقط (\"" + p.getBirthDateApprox() + "\")."
                : label(p) + " a seulement une date de naissance approximative (\"" + p.getBirthDateApprox() + "\").";
    }

    private String msgMarriageNoDate(String lang, Person p1, Person p2) {
        return "ar".equals(lang)
                ? "زواج نشط بين " + label(p1) + " و " + label(p2) + " بدون تاريخ بداية - قد يؤثر على دقة التسلسل الزمني."
                : "Mariage actif entre " + label(p1) + " et " + label(p2) + " sans date de debut - chronologie incertaine.";
    }

    private static String label(Person p) {
        String u = p.getUsualName();
        if (u != null && !u.isBlank()) {
            return u;
        }
        return p.getFirstName() + " " + p.getLastName();
    }
}
