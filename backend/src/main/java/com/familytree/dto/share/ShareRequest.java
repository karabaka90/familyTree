package com.familytree.dto.share;

import com.familytree.domain.TreePermission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ShareRequest {

    /**
     * TREE_LINK: generate or rotate anonymous tree link (requires treeId).
     * PERSON_KEY: generate person share key (requires personId).
     * GRANT_USER: share tree with registered user (requires treeId, granteeEmail, permission).
     */
    @NotNull
    private ShareAction action;

    private Long treeId;

    private java.util.UUID personId;

    @Email
    @Size(max = 320)
    private String granteeEmail;

    private TreePermission permission;

    public enum ShareAction {
        TREE_LINK,
        PERSON_KEY,
        GRANT_USER
    }
}
