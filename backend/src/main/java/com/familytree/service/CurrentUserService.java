package com.familytree.service;

import com.familytree.domain.User;
import com.familytree.exception.ForbiddenException;
import com.familytree.repository.UserRepository;
import com.familytree.security.AuthenticatedUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser au)) {
            throw new ForbiddenException("Authentication required");
        }
        return userRepository.findById(au.getId())
                .orElseThrow(() -> new ForbiddenException("User not found"));
    }
}
