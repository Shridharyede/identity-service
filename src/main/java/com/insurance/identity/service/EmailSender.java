
package com.insurance.identity.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmailSender {
    private static final Logger log =
            LoggerFactory.getLogger(EmailSender.class);

    private final String mode;

    public EmailSender(
            @Value("${app.email.mode:console}") String mode
    ) {
        this.mode = mode;
    }

    public void sendActivationLink(String email, String link) {
        if ("console".equalsIgnoreCase(mode)) {
            log.info("DEV ONLY activation link for {}: {}", email, link);
            return;
        }

        throw new IllegalStateException(
                "Configure a real email provider before enabling invitations"
        );
    }
}
