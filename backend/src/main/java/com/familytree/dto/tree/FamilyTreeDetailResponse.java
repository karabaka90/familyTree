package com.familytree.dto.tree;

import com.familytree.dto.person.PersonSummaryResponse;
import com.familytree.dto.relationship.RelationshipResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FamilyTreeDetailResponse {

    private FamilyTreeResponse tree;
    private List<PersonSummaryResponse> persons;
    private List<RelationshipResponse> relationships;
}
