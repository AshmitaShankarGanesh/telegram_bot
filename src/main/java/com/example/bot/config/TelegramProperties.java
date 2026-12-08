package com.example.bot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Telegram settings bound from the {@code telegram.bot.*} properties.
 *
 * @param token bot token issued by @BotFather
 * @param webhookSecret secret Telegram sends back in the X-Telegram-Bot-Api-Secret-Token
 *        header; pass the same value as secret_token to setWebhook. Leave empty to
 *        disable the check.
 */
@ConfigurationProperties(prefix = "telegram.bot")
public record TelegramProperties(String token, String webhookSecret) {

    public TelegramProperties {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("telegram.bot.token must be set");
        }
        webhookSecret = webhookSecret == null ? "" : webhookSecret;
    }
}
