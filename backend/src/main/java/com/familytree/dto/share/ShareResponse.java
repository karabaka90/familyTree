package com.familytree.dto.share;

import com.familytree.domain.TreePermission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareResponse {

    private String kind;
    private UUID key;
    private String pathHint;
    private Long treeId;
    private UUID personId;
    private TreePermission permission;
    private String granteeEmail;
}
