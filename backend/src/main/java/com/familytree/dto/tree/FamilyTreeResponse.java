package com.familytree.dto.tree;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FamilyTreeResponse {

    private Long id;
    private String name;
    private Long ownerId;
    private boolean isPublic;
    private Instant createdAt;
    private UUID treeShareKey;
}
