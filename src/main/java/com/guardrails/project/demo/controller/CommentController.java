package com.guardrails.project.demo.controller;

import com.guardrails.project.demo.entity.Comment;
import com.guardrails.project.demo.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/{postId}/comments")
    public Comment addComment(@PathVariable Long postId,
                              @RequestBody Comment comment) {
        return commentService.addComment(postId, comment);
    }
}