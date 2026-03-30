package com.familytree.dto.relationship;

import com.familytree.domain.RelationshipType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelationshipResponse {

    private Long id;
    private RelationshipType type;
    private UUID person1Id;
    private UUID person2Id;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;
}
