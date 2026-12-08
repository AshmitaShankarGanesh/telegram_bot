package com.example.bot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.ai.google.genai.api-key=test-key",
        "telegram.bot.token=test-token"
})
class TelegramBotApplicationTests {

    @Test
    void contextLoads() {
    }
}
