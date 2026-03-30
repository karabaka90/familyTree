package com.familytree.controller;

import com.familytree.dto.share.PersonShareViewResponse;
import com.familytree.dto.share.ShareRequest;
import com.familytree.dto.share.ShareResponse;
import com.familytree.service.CurrentUserService;
import com.familytree.service.ShareService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/share")
public class ShareController {

    private final ShareService shareService;
    private final CurrentUserService currentUserService;

    public ShareController(ShareService shareService, CurrentUserService currentUserService) {
        this.shareService = shareService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShareResponse share(@Valid @RequestBody ShareRequest request) {
        return shareService.share(currentUserService.requireCurrentUser(), request);
    }

    @GetMapping("/{key}")
    public PersonShareViewResponse getByKey(@PathVariable UUID key) {
        return shareService.getPersonByShareKey(key);
    }
}
