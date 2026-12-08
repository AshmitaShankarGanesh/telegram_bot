package com.example.bot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The subset of Telegram's Update object that this bot reads.
 * Telegram sends many more fields; they are ignored.
 * See https://core.telegram.org/bots/api#update
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TelegramUpdate(Message message) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Message(String text, Chat chat) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Chat(Long id) {}
}
