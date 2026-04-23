package com.guardrails.project.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;



@Service
public class RedisService {



    @Autowired
    private StringRedisTemplate redisTemplate;

    public Long increment(String key, long value) {
        return redisTemplate.opsForValue().increment(key, value);
    }

    public void setValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public String getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public boolean keyExists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public Long incrementBy(String key, long value) {
        return redisTemplate.opsForValue().increment(key, value);
    }
    public void setWithExpiry(String key, String value, long minutes) {
        redisTemplate.opsForValue().set(key, value, minutes, java.util.concurrent.TimeUnit.MINUTES);
    }

    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }
    public void pushToList(String key, String value) {
        redisTemplate.opsForList().rightPush(key, value);
    }

    public Long getListSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    public void deleteKey(String key) {
        redisTemplate.delete(key);
    }
}