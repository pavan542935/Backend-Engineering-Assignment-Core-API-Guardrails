package com.guardrails.project.demo.controller;

import com.guardrails.project.demo.entity.Post;
import com.guardrails.project.demo.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public Post createPost(@RequestBody Post post) {
        return postService.createPost(post);
    }
    @PostMapping("/{postId}/like")
    public String likePost(@PathVariable Long postId) {
        return postService.likePost(postId);
    }
}