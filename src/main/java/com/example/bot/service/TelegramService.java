package com.example.bot.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.bot.config.TelegramProperties;

@Service
public class TelegramService {

    /** Telegram rejects sendMessage text longer than 4096 characters. */
    static final int MAX_MESSAGE_LENGTH = 4096;

    private final RestClient restClient;

    public TelegramService(TelegramProperties properties) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.telegram.org/bot" + properties.token())
                .build();
    }

    public void sendMessage(Long chatId, String message) {
        for (String part : split(message)) {
            restClient.post()
                    .uri("/sendMessage")
                    .body(Map.of("chat_id", chatId, "text", part))
                    .retrieve()
                    .toBodilessEntity();
        }
    }

    /** Splits text into chunks Telegram accepts, preferring to break at newlines. */
    static List<String> split(String text) {
        List<String> parts = new ArrayList<>();
        String rest = text;
        while (rest.length() > MAX_MESSAGE_LENGTH) {
            int cut = rest.lastIndexOf('\n', MAX_MESSAGE_LENGTH);
            if (cut <= 0) {
                cut = MAX_MESSAGE_LENGTH;
            }
            parts.add(rest.substring(0, cut));
            rest = rest.substring(cut).stripLeading();
        }
        if (!rest.isEmpty()) {
            parts.add(rest);
        }
        return parts;
    }
}
