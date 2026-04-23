package com.guardrails.project.demo.service;


import com.guardrails.project.demo.entity.Post;
import com.guardrails.project.demo.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



import java.time.LocalDateTime;



@Service
public class PostService {
    @Autowired
    private ViralityService viralityService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private PostRepository postRepository;

    public Post createPost(Post post) {
        post.setCreatedAt(LocalDateTime.now());

        redisService.setValue("test", "hello");
        System.out.println(redisService.getValue("test"));

        return postRepository.save(post);
    }
    public String likePost(Long postId) {
        postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        viralityService.updateScore(postId, "HUMAN_LIKE");

        return "Post liked successfully";
    }
}