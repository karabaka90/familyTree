package com.familytree.controller;

import com.familytree.dto.chat.ChatMessageResponse;
import com.familytree.dto.chat.ChatNotifyRequest;
import com.familytree.dto.chat.ChatSendRequest;
import com.familytree.dto.chat.ChatThreadResponse;
import com.familytree.service.ChatService;
import com.familytree.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final CurrentUserService currentUserService;

    public ChatController(ChatService chatService, CurrentUserService currentUserService) {
        this.chatService = chatService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/notify")
    public ChatThreadResponse notifyPossibleMatch(@Valid @RequestBody ChatNotifyRequest request) {
        return chatService.notifyPossibleMatch(currentUserService.requireCurrentUser(), request);
    }

    @GetMapping("/threads")
    public List<ChatThreadResponse> listThreads() {
        return chatService.listThreads(currentUserService.requireCurrentUser());
    }

    @GetMapping("/threads/{threadId}/messages")
    public List<ChatMessageResponse> listMessages(@PathVariable Long threadId) {
        return chatService.listMessages(currentUserService.requireCurrentUser(), threadId);
    }

    @PostMapping("/threads/{threadId}/messages")
    public ChatMessageResponse sendMessage(@PathVariable Long threadId, @Valid @RequestBody ChatSendRequest request) {
        return chatService.send(currentUserService.requireCurrentUser(), threadId, request.getContent());
    }
}
