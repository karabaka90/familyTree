package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.User;
import com.familytree.dto.person.PersonSummaryResponse;
import com.familytree.dto.relationship.RelationshipResponse;
import com.familytree.dto.tree.FamilyTreeCreateRequest;
import com.familytree.dto.tree.FamilyTreeDetailResponse;
import com.familytree.dto.tree.FamilyTreeResponse;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.RelationshipRepository;
import com.familytree.repository.TreeAccessRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FamilyTreeService {

    private final FamilyTreeRepository familyTreeRepository;
    private final PersonRepository personRepository;
    private final RelationshipRepository relationshipRepository;
    private final TreeAccessRepository treeAccessRepository;
    private final AccessControlService accessControlService;
    private final DtoMapper dtoMapper;

    public FamilyTreeService(
            FamilyTreeRepository familyTreeRepository,
            PersonRepository personRepository,
            RelationshipRepository relationshipRepository,
            TreeAccessRepository treeAccessRepository,
            AccessControlService accessControlService,
            DtoMapper dtoMapper
    ) {
        this.familyTreeRepository = familyTreeRepository;
        this.personRepository = personRepository;
        this.relationshipRepository = relationshipRepository;
        this.treeAccessRepository = treeAccessRepository;
        this.accessControlService = accessControlService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public FamilyTreeResponse create(User owner, FamilyTreeCreateRequest req) {
        FamilyTree tree = FamilyTree.builder()
                .name(req.getName().trim())
                .owner(owner)
                .isPublic(req.isPublic())
                .createdAt(Instant.now())
                .treeShareKey(null)
                .build();
        tree = familyTreeRepository.save(tree);
        return dtoMapper.toResponse(tree);
    }

    @Transactional(readOnly = true)
    public List<FamilyTreeResponse> listAccessibleTrees(User user) {
        return familyTreeRepository.findByOwnerIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(dtoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FamilyTreeDetailResponse getDetailForUser(Long treeId, User user) {
        FamilyTree tree = familyTreeRepository.findById(treeId)
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        accessControlService.requireView(user, tree);
        return buildDetail(tree);
    }

    @Transactional(readOnly = true)
    public FamilyTreeDetailResponse getDetailByShareKey(UUID shareKey) {
        FamilyTree tree = familyTreeRepository.findByTreeShareKey(shareKey)
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        return buildDetail(tree);
    }

    private FamilyTreeDetailResponse buildDetail(FamilyTree tree) {
        List<PersonSummaryResponse> persons = personRepository.findByTreeId(tree.getId()).stream()
                .map(dtoMapper::toSummary)
                .toList();
        List<RelationshipResponse> rels = relationshipRepository.findByTreeId(tree.getId()).stream()
                .map(dtoMapper::toResponse)
                .toList();
        return FamilyTreeDetailResponse.builder()
                .tree(dtoMapper.toResponse(tree))
                .persons(persons)
                .relationships(rels)
                .build();
    }
}
