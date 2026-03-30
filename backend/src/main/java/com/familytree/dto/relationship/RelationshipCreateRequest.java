package com.familytree.dto.relationship;

import com.familytree.domain.RelationshipType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class RelationshipCreateRequest {

    @NotNull
    private RelationshipType type;

    @NotNull
    private UUID person1Id;

    @NotNull
    private UUID person2Id;

    private LocalDate startDate;

    private LocalDate endDate;

    private boolean active = true;
}
