package com.guardrails.project.demo.repository;

import com.guardrails.project.demo.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}