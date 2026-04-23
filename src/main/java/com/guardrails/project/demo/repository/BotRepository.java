package com.guardrails.project.demo.repository;

import com.guardrails.project.demo.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotRepository extends JpaRepository<Bot, Long> {
}