package com.example.bot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class TelegramServiceTest {

    @Test
    void shortMessageIsOnePart() {
        assertEquals(List.of("hello"), TelegramService.split("hello"));
    }

    @Test
    void longMessageIsSplitUnderTheLimit() {
        String line = "x".repeat(100) + "\n";
        String text = line.repeat(100); // 10,100 chars

        List<String> parts = TelegramService.split(text);

        assertTrue(parts.size() > 1);
        parts.forEach(p -> assertTrue(p.length() <= TelegramService.MAX_MESSAGE_LENGTH));
        assertEquals(text.replace("\n", ""), String.join("", parts).replace("\n", ""));
    }

    @Test
    void textWithoutNewlinesIsHardSplit() {
        List<String> parts = TelegramService.split("a".repeat(9000));
        assertEquals(List.of(4096, 4096, 808), parts.stream().map(String::length).toList());
    }
}
