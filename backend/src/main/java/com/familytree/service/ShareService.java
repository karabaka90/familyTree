package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.Person;
import com.familytree.domain.ShareKey;
import com.familytree.domain.TreeAccess;
import com.familytree.domain.TreePermission;
import com.familytree.domain.User;
import com.familytree.dto.share.PersonShareViewResponse;
import com.familytree.dto.share.ShareRequest;
import com.familytree.dto.share.ShareResponse;
import com.familytree.exception.BadRequestException;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.ShareKeyRepository;
import com.familytree.repository.TreeAccessRepository;
import com.familytree.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ShareService {

    private final FamilyTreeRepository familyTreeRepository;
    private final PersonRepository personRepository;
    private final ShareKeyRepository shareKeyRepository;
    private final TreeAccessRepository treeAccessRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final DtoMapper dtoMapper;

    public ShareService(
            FamilyTreeRepository familyTreeRepository,
            PersonRepository personRepository,
            ShareKeyRepository shareKeyRepository,
            TreeAccessRepository treeAccessRepository,
            UserRepository userRepository,
            AccessControlService accessControlService,
            DtoMapper dtoMapper
    ) {
        this.familyTreeRepository = familyTreeRepository;
        this.personRepository = personRepository;
        this.shareKeyRepository = shareKeyRepository;
        this.treeAccessRepository = treeAccessRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public ShareResponse share(User actor, ShareRequest req) {
        return switch (req.getAction()) {
            case TREE_LINK -> treeLink(actor, req.getTreeId());
            case PERSON_KEY -> personKey(actor, req.getPersonId());
            case GRANT_USER -> grantUser(actor, req.getTreeId(), req.getGranteeEmail(), req.getPermission());
        };
    }

    private ShareResponse treeLink(User actor, Long treeId) {
        if (treeId == null) {
            throw new BadRequestException("treeId is required");
        }
        FamilyTree tree = familyTreeRepository.findById(treeId)
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        accessControlService.requireEdit(actor, tree);
        UUID key = UUID.randomUUID();
        tree.setTreeShareKey(key);
        familyTreeRepository.save(tree);
        return ShareResponse.builder()
                .kind("TREE_LINK")
                .key(key)
                .pathHint("/api/trees/share/" + key)
                .treeId(tree.getId())
                .build();
    }

    private ShareResponse personKey(User actor, UUID personId) {
        if (personId == null) {
            throw new BadRequestException("personId is required");
        }
        Person person = personRepository.findByIdFetched(personId)
                .orElseThrow(() -> new NotFoundException("Person not found"));
        accessControlService.requireEdit(actor, person.getTree());
        UUID key = UUID.randomUUID();
        ShareKey sk = ShareKey.builder()
                .person(person)
                .key(key)
                .enabled(true)
                .build();
        shareKeyRepository.save(sk);
        return ShareResponse.builder()
                .kind("PERSON_KEY")
                .key(key)
                .pathHint("/api/share/" + key)
                .personId(person.getId())
                .treeId(person.getTree().getId())
                .build();
    }

    private ShareResponse grantUser(User actor, Long treeId, String email, TreePermission permission) {
        if (treeId == null || email == null || email.isBlank() || permission == null) {
            throw new BadRequestException("treeId, granteeEmail and permission are required");
        }
        FamilyTree tree = familyTreeRepository.findById(treeId)
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        if (!tree.getOwner().getId().equals(actor.getId())) {
            throw new BadRequestException("Only the tree owner can grant user access");
        }
        User grantee = userRepository.findByEmailIgnoreCase(email.trim().toLowerCase())
                .orElseThrow(() -> new NotFoundException("Grantee user not found"));
        if (grantee.getId().equals(actor.getId())) {
            throw new BadRequestException("Cannot grant access to yourself");
        }
        TreeAccess access = treeAccessRepository.findByTreeIdAndUserId(treeId, grantee.getId())
                .orElseGet(() -> TreeAccess.builder().tree(tree).user(grantee).permission(permission).build());
        access.setPermission(permission);
        treeAccessRepository.save(access);
        return ShareResponse.builder()
                .kind("GRANT_USER")
                .treeId(treeId)
                .granteeEmail(grantee.getEmail())
                .permission(permission)
                .build();
    }

    @Transactional(readOnly = true)
    public PersonShareViewResponse getPersonByShareKey(UUID key) {
        ShareKey sk = shareKeyRepository.findActiveByKeyFetched(key)
                .orElseThrow(() -> new NotFoundException("Share link not found or disabled"));
        Person full = personRepository.findByIdFetched(sk.getPerson().getId())
                .orElse(sk.getPerson());
        var dto = dtoMapper.toResponse(full);
        dto.setContact(null);
        return PersonShareViewResponse.builder()
                .person(dto)
                .treeId(full.getTree().getId())
                .treeName(full.getTree().getName())
                .build();
    }
}
