package com.familytree.controller;

import com.familytree.dto.user.UserContactResponse;
import com.familytree.service.CurrentUserService;
import com.familytree.service.UserDirectoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserDirectoryService userDirectoryService;
    private final CurrentUserService currentUserService;

    public UserController(UserDirectoryService userDirectoryService, CurrentUserService currentUserService) {
        this.userDirectoryService = userDirectoryService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/search")
    public List<UserContactResponse> search(@RequestParam("q") String q) {
        return userDirectoryService.search(q, currentUserService.requireCurrentUser());
    }
}
