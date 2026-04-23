package com.guardrails.project.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private RedisService redisService;

    public void handleNotification(Long userId, String message) {

        String cooldownKey = "user:" + userId + ":notif_cooldown";
        String listKey = "user:" + userId + ":pending_notifs";

        System.out.println("Checking cooldown for: " + cooldownKey);

        if (redisService.keyExists(cooldownKey)) {

            System.out.println("COOLDOWN ACTIVE → pushing to list");

            redisService.pushToList(listKey, message);

        } else {

            System.out.println("NO COOLDOWN → sending notification");

            System.out.println("Push Notification → User " + userId + ": " + message);

            redisService.setWithExpiry(cooldownKey, "active", 15);
        }
    }
}