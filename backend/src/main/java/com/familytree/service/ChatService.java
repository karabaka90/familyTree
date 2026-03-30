package com.familytree.service;

import com.familytree.domain.ChatMessage;
import com.familytree.domain.ChatThread;
import com.familytree.domain.FamilyTree;
import com.familytree.domain.User;
import com.familytree.dto.chat.ChatMessageResponse;
import com.familytree.dto.chat.ChatNotifyRequest;
import com.familytree.dto.chat.ChatThreadResponse;
import com.familytree.exception.BadRequestException;
import com.familytree.exception.ForbiddenException;
import com.familytree.exception.NotFoundException;
import com.familytree.repository.ChatMessageRepository;
import com.familytree.repository.ChatThreadRepository;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ChatService {

    private final ChatThreadRepository chatThreadRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final FamilyTreeRepository familyTreeRepository;
    private final MailNotificationService mailNotificationService;

    public ChatService(
            ChatThreadRepository chatThreadRepository,
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository,
            FamilyTreeRepository familyTreeRepository,
            MailNotificationService mailNotificationService
    ) {
        this.chatThreadRepository = chatThreadRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.familyTreeRepository = familyTreeRepository;
        this.mailNotificationService = mailNotificationService;
    }

    @Transactional
    public ChatThreadResponse notifyPossibleMatch(User actor, ChatNotifyRequest req) {
        if (actor.getId().equals(req.getTargetUserId())) {
            throw new BadRequestException("Cannot notify yourself");
        }
        User target = userRepository.findById(req.getTargetUserId())
                .orElseThrow(() -> new NotFoundException("Target user not found"));
        FamilyTree targetTree = familyTreeRepository.findById(req.getTargetTreeId())
                .orElseThrow(() -> new NotFoundException("Tree not found"));
        if (!targetTree.getOwner().getId().equals(target.getId())) {
            throw new BadRequestException("Target user must own the target tree");
        }
        ChatThread thread = getOrCreateThread(actor, target);
        String msg = "Bonjour, j'ai trouve une possible relation genetique entre \""
                + req.getSourcePersonLabel() + "\" (mon arbre) et \"" + req.getTargetPersonLabel()
                + "\" (votre arbre #" + req.getTargetTreeId() + "). Souhaitez-vous echanger ?";
        addMessage(thread, actor, msg);
        mailNotificationService.notifyNewChatMessage(target, actor, msg);
        return toThread(thread, actor);
    }

    @Transactional(readOnly = true)
    public List<ChatThreadResponse> listThreads(User actor) {
        return chatThreadRepository.findAllForUser(actor.getId()).stream()
                .map(t -> toThread(t, actor))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> listMessages(User actor, Long threadId) {
        ChatThread t = chatThreadRepository.findById(threadId)
                .orElseThrow(() -> new NotFoundException("Thread not found"));
        requireParticipant(actor, t);
        return chatMessageRepository.findByThreadIdOrdered(threadId).stream()
                .map(this::toMessage)
                .toList();
    }

    @Transactional
    public ChatMessageResponse send(User actor, Long threadId, String content) {
        ChatThread t = chatThreadRepository.findById(threadId)
                .orElseThrow(() -> new NotFoundException("Thread not found"));
        requireParticipant(actor, t);
        ChatMessage m = addMessage(t, actor, content);
        User recipient = t.getUser1().getId().equals(actor.getId()) ? t.getUser2() : t.getUser1();
        mailNotificationService.notifyNewChatMessage(recipient, actor, content);
        return toMessage(m);
    }

    private ChatThread getOrCreateThread(User a, User b) {
        Long low = Math.min(a.getId(), b.getId());
        Long high = Math.max(a.getId(), b.getId());
        return chatThreadRepository.findBetweenUsers(low, high).orElseGet(() -> {
            User u1 = a.getId().equals(low) ? a : b;
            User u2 = a.getId().equals(low) ? b : a;
            return chatThreadRepository.save(ChatThread.builder()
                    .user1(u1)
                    .user2(u2)
                    .createdAt(Instant.now())
                    .build());
        });
    }

    private ChatMessage addMessage(ChatThread thread, User sender, String content) {
        String txt = content == null ? "" : content.trim();
        if (txt.isBlank()) {
            throw new BadRequestException("Message content is required");
        }
        return chatMessageRepository.save(ChatMessage.builder()
                .thread(thread)
                .sender(sender)
                .content(txt)
                .createdAt(Instant.now())
                .build());
    }

    private void requireParticipant(User actor, ChatThread t) {
        boolean ok = t.getUser1().getId().equals(actor.getId()) || t.getUser2().getId().equals(actor.getId());
        if (!ok) {
            throw new ForbiddenException("You are not a participant of this chat");
        }
    }

    private ChatThreadResponse toThread(ChatThread t, User actor) {
        User peer = t.getUser1().getId().equals(actor.getId()) ? t.getUser2() : t.getUser1();
        return ChatThreadResponse.builder()
                .id(t.getId())
                .peerUserId(peer.getId())
                .peerEmail(peer.getEmail())
                .build();
    }

    private ChatMessageResponse toMessage(ChatMessage m) {
        return ChatMessageResponse.builder()
                .id(m.getId())
                .senderUserId(m.getSender().getId())
                .senderEmail(m.getSender().getEmail())
                .content(m.getContent())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
