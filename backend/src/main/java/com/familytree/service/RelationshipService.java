package com.familytree.service;

import com.familytree.domain.Person;
import com.familytree.domain.Relationship;
import com.familytree.domain.RelationshipType;
import com.familytree.domain.User;
import com.familytree.dto.relationship.RelationshipCreateRequest;
import com.familytree.dto.relationship.RelationshipResponse;
import com.familytree.exception.BadRequestException;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.RelationshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RelationshipService {

    private final RelationshipRepository relationshipRepository;
    private final PersonRepository personRepository;
    private final AccessControlService accessControlService;
    private final DtoMapper dtoMapper;

    public RelationshipService(
            RelationshipRepository relationshipRepository,
            PersonRepository personRepository,
            AccessControlService accessControlService,
            DtoMapper dtoMapper
    ) {
        this.relationshipRepository = relationshipRepository;
        this.personRepository = personRepository;
        this.accessControlService = accessControlService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public RelationshipResponse create(User actor, RelationshipCreateRequest req) {
        if (req.getPerson1Id().equals(req.getPerson2Id())) {
            throw new BadRequestException("A person cannot relate to themselves");
        }
        Person p1 = personRepository.findByIdFetched(req.getPerson1Id())
                .orElseThrow(() -> new NotFoundException("Person not found"));
        Person p2 = personRepository.findByIdFetched(req.getPerson2Id())
                .orElseThrow(() -> new NotFoundException("Person not found"));
        if (!p1.getTree().getId().equals(p2.getTree().getId())) {
            throw new BadRequestException("Both persons must belong to the same tree");
        }
        accessControlService.requireEdit(actor, p1.getTree());

        if (req.getType() == RelationshipType.PARENT) {
            validateParentChild(p1, p2);
        }

        if (req.getType() == RelationshipType.MARRIAGE) {
            validateMarriage(p1, p2, req.isActive());
        }

        if (req.getType() == RelationshipType.SIBLING) {
            validateSibling(p1, p2, req.isActive());
        }

        Relationship r = Relationship.builder()
                .type(req.getType())
                .person1(p1)
                .person2(p2)
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .active(req.isActive())
                .build();
        r = relationshipRepository.save(r);
        return dtoMapper.toResponse(r);
    }

    private void validateParentChild(Person parent, Person child) {
        if (parent.getId().equals(child.getId())) {
            throw new BadRequestException("Invalid parent/child");
        }
    }

    private void validateMarriage(Person p1, Person p2, boolean active) {
        if (!active) {
            return;
        }
        if (hasActiveMarriageBetween(p1.getId(), p2.getId())) {
            throw new BadRequestException("An active marriage already exists between these two persons");
        }
    }

    private boolean hasActiveMarriageBetween(UUID a, UUID b) {
        return hasActiveUndirectedEdgeBetween(RelationshipType.MARRIAGE, a, b);
    }

    private void validateSibling(Person p1, Person p2, boolean active) {
        if (!active) {
            return;
        }
        if (hasActiveUndirectedEdgeBetween(RelationshipType.SIBLING, p1.getId(), p2.getId())) {
            throw new BadRequestException("An active sibling link already exists between these two persons");
        }
    }

    private boolean hasActiveUndirectedEdgeBetween(RelationshipType type, UUID a, UUID b) {
        return relationshipRepository.findAllForPerson(a).stream()
                .filter(rel -> rel.getType() == type)
                .filter(Relationship::isActive)
                .anyMatch(rel ->
                        (rel.getPerson1().getId().equals(a) && rel.getPerson2().getId().equals(b))
                                || (rel.getPerson1().getId().equals(b) && rel.getPerson2().getId().equals(a))
                );
    }

    @Transactional(readOnly = true)
    public List<RelationshipResponse> listForPerson(User actor, UUID personId) {
        Person p = personRepository.findByIdFetched(personId)
                .orElseThrow(() -> new NotFoundException("Person not found"));
        accessControlService.requireView(actor, p.getTree());
        return relationshipRepository.findAllForPerson(personId).stream()
                .map(dtoMapper::toResponse)
                .toList();
    }
}
