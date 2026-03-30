package com.familytree.controller;

import com.familytree.dto.relationship.RelationshipCreateRequest;
import com.familytree.dto.relationship.RelationshipResponse;
import com.familytree.service.CurrentUserService;
import com.familytree.service.RelationshipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/relationships")
public class RelationshipController {

    private final RelationshipService relationshipService;
    private final CurrentUserService currentUserService;

    public RelationshipController(RelationshipService relationshipService, CurrentUserService currentUserService) {
        this.relationshipService = relationshipService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RelationshipResponse create(@Valid @RequestBody RelationshipCreateRequest request) {
        return relationshipService.create(currentUserService.requireCurrentUser(), request);
    }

    @GetMapping("/{personId}")
    public List<RelationshipResponse> listForPerson(@PathVariable UUID personId) {
        return relationshipService.listForPerson(currentUserService.requireCurrentUser(), personId);
    }
}
