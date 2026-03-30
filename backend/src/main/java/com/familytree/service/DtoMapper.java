package com.familytree.service;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.Person;
import com.familytree.domain.Relationship;
import com.familytree.dto.person.PersonResponse;
import com.familytree.dto.person.PersonSummaryResponse;
import com.familytree.dto.relationship.RelationshipResponse;
import com.familytree.dto.tree.FamilyTreeResponse;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DtoMapper {

    public FamilyTreeResponse toResponse(FamilyTree tree) {
        return FamilyTreeResponse.builder()
                .id(tree.getId())
                .name(tree.getName())
                .ownerId(tree.getOwner().getId())
                .isPublic(tree.isPublic())
                .createdAt(tree.getCreatedAt())
                .treeShareKey(tree.getTreeShareKey())
                .build();
    }

    public PersonResponse toResponse(Person p) {
        return PersonResponse.builder()
                .id(p.getId())
                .commercialId(toCommercialId(p))
                .treeId(p.getTree().getId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .usualName(p.getUsualName())
                .birthDate(p.getBirthDate())
                .birthDateApprox(p.getBirthDateApprox())
                .gender(p.getGender())
                .alive(p.isAlive())
                .birthPlace(p.getBirthPlace())
                .contact(p.getContact())
                .imageUrl(p.getImageUrl())
                .createdByUserId(p.getCreatedBy().getId())
                .build();
    }

    public PersonSummaryResponse toSummary(Person p) {
        return PersonSummaryResponse.builder()
                .id(p.getId())
                .commercialId(toCommercialId(p))
                .treeId(p.getTree().getId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .usualName(p.getUsualName())
                .imageUrl(p.getImageUrl())
                .gender(p.getGender())
                .alive(p.isAlive())
                .build();
    }

    public RelationshipResponse toResponse(Relationship r) {
        return RelationshipResponse.builder()
                .id(r.getId())
                .type(r.getType())
                .person1Id(r.getPerson1().getId())
                .person2Id(r.getPerson2().getId())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .active(r.isActive())
                .build();
    }

    private String toCommercialId(Person p) {
        String raw = p.getId().toString().replace("-", "").toUpperCase(Locale.ROOT);
        String shortPart = raw.length() >= 8 ? raw.substring(0, 8) : raw;
        return "FT-" + p.getTree().getId() + "-P-" + shortPart;
    }
}
