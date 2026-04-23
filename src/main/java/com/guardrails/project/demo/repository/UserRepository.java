package com.guardrails.project.demo.repository;

import com.guardrails.project.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}