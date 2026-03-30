package com.familytree.service;

import com.familytree.domain.User;
import com.familytree.dto.user.UserContactResponse;
import com.familytree.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserDirectoryService {

    private final UserRepository userRepository;

    public UserDirectoryService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserContactResponse> search(String q, User actor) {
        String query = q == null ? "" : q.trim();
        if (query.length() < 2) {
            return List.of();
        }
        return userRepository.searchByEmail(query).stream()
                .filter(u -> !u.getId().equals(actor.getId()))
                .limit(15)
                .map(this::toContact)
                .toList();
    }

    public UserContactResponse toContact(User u) {
        return UserContactResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .build();
    }
}
