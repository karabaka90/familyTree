package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.Person;
import com.familytree.domain.User;
import com.familytree.dto.person.PersonCreateRequest;
import com.familytree.dto.person.PersonResponse;
import com.familytree.dto.person.PersonUpdateRequest;
import com.familytree.exception.BadRequestException;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.RelationshipRepository;
import com.familytree.repository.ShareKeyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PersonService {

    private final PersonRepository personRepository;
    private final FamilyTreeRepository familyTreeRepository;
    private final RelationshipRepository relationshipRepository;
    private final ShareKeyRepository shareKeyRepository;
    private final AccessControlService accessControlService;
    private final DtoMapper dtoMapper;

    public PersonService(
            PersonRepository personRepository,
            FamilyTreeRepository familyTreeRepository,
            RelationshipRepository relationshipRepository,
            ShareKeyRepository shareKeyRepository,
            AccessControlService accessControlService,
            DtoMapper dtoMapper
    ) {
        this.personRepository = personRepository;
        this.familyTreeRepository = familyTreeRepository;
        this.relationshipRepository = relationshipRepository;
        this.shareKeyRepository = shareKeyRepository;
        this.accessControlService = accessControlService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public PersonResponse create(User actor, PersonCreateRequest req) {
        FamilyTree tree = familyTreeRepository.findById(req.getTreeId())
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        accessControlService.requireEdit(actor, tree);
        Person p = Person.builder()
                .id(UUID.randomUUID())
                .firstName(req.getFirstName().trim())
                .lastName(req.getLastName().trim())
                .usualName(trimToNull(req.getUsualName()))
                .birthDate(req.getBirthDate())
                .birthDateApprox(trimToNull(req.getBirthDateApprox()))
                .gender(req.getGender())
                .alive(req.isAlive())
                .birthPlace(trimToNull(req.getBirthPlace()))
                .contact(trimToNull(req.getContact()))
                .imageUrl(trimToNull(req.getImageUrl()))
                .createdBy(actor)
                .tree(tree)
                .build();
        p = personRepository.save(p);
        return applyPrivacy(dtoMapper.toResponse(p), actor, tree);
    }

    @Transactional(readOnly = true)
    public PersonResponse get(User actor, UUID personId) {
        Person p = personRepository.findByIdFetched(personId)
                .orElseThrow(() -> new NotFoundException("Person not found"));
        accessControlService.requireView(actor, p.getTree());
        return applyPrivacy(dtoMapper.toResponse(p), actor, p.getTree());
    }

    @Transactional
    public PersonResponse update(User actor, UUID personId, PersonUpdateRequest req) {
        Person p = personRepository.findByIdFetched(personId)
                .orElseThrow(() -> new NotFoundException("Person not found"));
        accessControlService.requireEdit(actor, p.getTree());
        p.setFirstName(req.getFirstName().trim());
        p.setLastName(req.getLastName().trim());
        p.setUsualName(trimToNull(req.getUsualName()));
        p.setBirthDate(req.getBirthDate());
        p.setBirthDateApprox(trimToNull(req.getBirthDateApprox()));
        p.setGender(req.getGender());
        p.setAlive(req.isAlive());
        p.setBirthPlace(trimToNull(req.getBirthPlace()));
        p.setContact(trimToNull(req.getContact()));
        p.setImageUrl(trimToNull(req.getImageUrl()));
        p = personRepository.save(p);
        return applyPrivacy(dtoMapper.toResponse(p), actor, p.getTree());
    }

    @Transactional
    public void delete(User actor, UUID personId) {
        Person p = personRepository.findByIdFetched(personId)
                .orElseThrow(() -> new NotFoundException("Person not found"));
        accessControlService.requireEdit(actor, p.getTree());
        shareKeyRepository.deleteByPersonId(personId);
        relationshipRepository.deleteAllInvolvingPerson(personId);
        personRepository.delete(p);
    }

    private PersonResponse applyPrivacy(PersonResponse dto, User actor, FamilyTree tree) {
        boolean privileged = tree.getOwner().getId().equals(actor.getId())
                || accessControlService.canEditTree(actor, tree);
        if (!privileged) {
            dto.setContact(null);
        }
        return dto;
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
