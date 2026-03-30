package com.familytree.service;

import com.familytree.domain.User;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailNotificationService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String fromAddress;
    private final String appUrl;

    public MailNotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.mail.from:no-reply@familytree.local}") String fromAddress,
            @Value("${app.frontend.url:http://localhost:5173}") String appUrl
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.fromAddress = fromAddress;
        this.appUrl = appUrl;
    }

    public void notifyNewChatMessage(User recipient, User sender, String preview) {
        JavaMailSender mailSender;
        try {
            mailSender = mailSenderProvider.getIfAvailable();
        } catch (Exception e) {
            return;
        }
        if (mailSender == null || recipient == null || recipient.getEmail() == null) {
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(recipient.getEmail());
            mail.setSubject("FamilyTree - Nouveau message recu");
            mail.setText("""
                    Bonjour,

                    Vous avez recu un nouveau message sur FamilyTree.
                    Expediteur: %s

                    Apercu:
                    %s

                    Ouvrir les notifications:
                    %s/notifications
                    """.formatted(
                    sender != null ? sender.getEmail() : "utilisateur",
                    preview == null ? "" : preview,
                    appUrl
            ));
            mailSender.send(mail);
        } catch (Exception ignored) {
            // Non-blocking: email failures must not break chat flow.
        }
    }
}
