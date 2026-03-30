package com.familytree.controller;

import com.familytree.dto.ai.GenealogyInsightRequest;
import com.familytree.dto.ai.GenealogyInsightResponse;
import com.familytree.dto.tree.FamilyTreeCreateRequest;
import com.familytree.dto.tree.FamilyTreeDetailResponse;
import com.familytree.dto.tree.FamilyTreeResponse;
import com.familytree.service.CurrentUserService;
import com.familytree.service.FamilyTreeService;
import com.familytree.service.GenealogyInsightService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trees")
public class FamilyTreeController {

    private final FamilyTreeService familyTreeService;
    private final GenealogyInsightService genealogyInsightService;
    private final CurrentUserService currentUserService;

    public FamilyTreeController(
            FamilyTreeService familyTreeService,
            GenealogyInsightService genealogyInsightService,
            CurrentUserService currentUserService
    ) {
        this.familyTreeService = familyTreeService;
        this.genealogyInsightService = genealogyInsightService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public FamilyTreeResponse create(@Valid @RequestBody FamilyTreeCreateRequest request) {
        return familyTreeService.create(currentUserService.requireCurrentUser(), request);
    }

    @GetMapping
    public List<FamilyTreeResponse> listMine() {
        return familyTreeService.listAccessibleTrees(currentUserService.requireCurrentUser());
    }

    @GetMapping("/{id}")
    public FamilyTreeDetailResponse get(@PathVariable Long id) {
        return familyTreeService.getDetailForUser(id, currentUserService.requireCurrentUser());
    }

    @GetMapping("/share/{key}")
    public FamilyTreeDetailResponse shareView(@PathVariable UUID key) {
        return familyTreeService.getDetailByShareKey(key);
    }

    @PostMapping("/{id}/ai/insights")
    public GenealogyInsightResponse insights(
            @PathVariable Long id,
            @RequestBody(required = false) GenealogyInsightRequest body
    ) {
        return genealogyInsightService.insights(currentUserService.requireCurrentUser(), id, body);
    }
}
