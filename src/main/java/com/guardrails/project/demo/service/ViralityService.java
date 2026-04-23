package com.guardrails.project.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ViralityService {

    @Autowired
    private RedisService redisService;

    public void updateScore(Long postId, String actionType) {

        String key = "post:" + postId + ":virality_score";

        long increment = 0;

        switch (actionType) {
            case "BOT_REPLY":
                increment = 1;
                break;
            case "HUMAN_LIKE":
                increment = 20;
                break;
            case "HUMAN_COMMENT":
                increment = 50;
                break;
        }

        redisService.incrementBy(key, increment);
    }
}