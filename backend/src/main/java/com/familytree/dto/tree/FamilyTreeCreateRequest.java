package com.familytree.dto.tree;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FamilyTreeCreateRequest {

    @NotBlank
    @Size(max = 200)
    private String name;

    @JsonProperty("isPublic")
    @JsonAlias("public")
    private boolean isPublic;
}
