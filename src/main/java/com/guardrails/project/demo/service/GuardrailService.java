package com.guardrails.project.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GuardrailService {

    @Autowired
    private RedisService redisService;

    //  Horizontal Cap
    public void checkBotLimit(Long postId) {
        String key = "post:" + postId + ":bot_count";

        Long count = redisService.increment(key);

        if (count > 100) {
            throw new RuntimeException("Bot limit exceeded (429)");
        }
    }

    //  Vertical Cap
    public void checkDepth(int depth) {
        if (depth > 20) {
            throw new RuntimeException("Max depth exceeded");
        }
    }

    // Cooldown Cap
    public void checkCooldown(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;

        if (redisService.keyExists(key)) {
            throw new RuntimeException("Cooldown active");
        }

        redisService.setWithExpiry(key, "active", 10);
    }
}