package com.example.bot.controller;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bot.config.TelegramProperties;
import com.example.bot.dto.TelegramUpdate;
import com.example.bot.service.AiService;
import com.example.bot.service.TelegramService;

@RestController
@RequestMapping("/telegram")
public class TelegramController {

    private static final Logger log = LoggerFactory.getLogger(TelegramController.class);

    private final AiService aiService;
    private final TelegramService telegramService;
    private final String webhookSecret;

    public TelegramController(
            AiService aiService,
            TelegramService telegramService,
            TelegramProperties properties) {
        this.aiService = aiService;
        this.telegramService = telegramService;
        this.webhookSecret = properties.webhookSecret();
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> receiveMessage(
            @RequestHeader(name = "X-Telegram-Bot-Api-Secret-Token", required = false) String secretHeader,
            @RequestBody TelegramUpdate update) {

        if (!webhookSecret.isEmpty() && !secretMatches(secretHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (update.message() == null
                || update.message().text() == null
                || update.message().chat() == null) {
            return ResponseEntity.ok().build();
        }

        Long chatId = update.message().chat().id();
        String userMessage = update.message().text();

        // Reply to Telegram right away and do the slow Gemini call in the background.
        // If the webhook is slow or returns an error, Telegram resends the same update,
        // which would produce duplicate answers.
        Thread.startVirtualThread(() -> handleMessage(chatId, userMessage));

        return ResponseEntity.ok().build();
    }

    private void handleMessage(Long chatId, String userMessage) {
        try {
            String aiResponse = aiService.getResponse(userMessage);
            if (aiResponse == null || aiResponse.isBlank()) {
                aiResponse = "Sorry, I couldn't come up with a response. Please try again.";
            }
            telegramService.sendMessage(chatId, aiResponse);
        } catch (Exception e) {
            log.error("Failed to answer chat {}", chatId, e);
            try {
                telegramService.sendMessage(chatId, "Sorry, something went wrong. Please try again.");
            } catch (Exception sendError) {
                log.error("Failed to send error message to chat {}", chatId, sendError);
            }
        }
    }

    private boolean secretMatches(String header) {
        return header != null && MessageDigest.isEqual(
                header.getBytes(StandardCharsets.UTF_8),
                webhookSecret.getBytes(StandardCharsets.UTF_8));
    }
}
