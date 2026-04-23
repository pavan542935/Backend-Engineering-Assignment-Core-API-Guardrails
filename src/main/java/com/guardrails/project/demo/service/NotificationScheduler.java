package com.guardrails.project.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class NotificationScheduler {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void processNotifications() {

        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if (keys == null) return;

        for (String key : keys) {

            Long count = redisTemplate.opsForList().size(key);

            if (count != null && count > 0) {

                String userId = key.split(":")[1];

                System.out.println("Summarized Notification → User " + userId +
                        ": Bot interactions count = " + count);

                // Clear list
                redisTemplate.delete(key);
            }
        }
    }
}