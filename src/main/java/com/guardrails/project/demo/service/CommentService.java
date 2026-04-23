package com.guardrails.project.demo.service;

import com.guardrails.project.demo.entity.Comment;
import com.guardrails.project.demo.entity.Post;
import com.guardrails.project.demo.repository.BotRepository;
import com.guardrails.project.demo.repository.CommentRepository;
import com.guardrails.project.demo.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private BotRepository botRepository;

    @Autowired
    private GuardrailService guardrailService;

    @Autowired
    private ViralityService viralityService;

    @Autowired
    private NotificationService notificationService;

    public Comment addComment(Long postId, Comment comment) {

        // Step 1: Validate post
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        boolean isBot = isBot(comment.getAuthorId());

        //  Step 2: Apply guardrails ONLY for bots
        if (isBot) {
            guardrailService.checkBotLimit(postId);
            guardrailService.checkDepth(comment.getDepthLevel());

            // assuming post author is human
            guardrailService.checkCooldown(comment.getAuthorId(), post.getAuthorId());
        }

        //  Step 3: Set required fields
        comment.setPostId(postId);
        comment.setCreatedAt(LocalDateTime.now());

        //  Step 4: Save to DB (ONLY after Redis checks)
        Comment saved = commentRepository.save(comment);

        // Step 5: Update virality correctly
        if (isBot) {
            viralityService.updateScore(postId, "BOT_REPLY");
        } else {
            viralityService.updateScore(postId, "HUMAN_COMMENT");
        }
        if (isBot) {
            notificationService.handleNotification(post.getAuthorId(),
                    "Bot " + comment.getAuthorId() + " replied to your post");
            System.out.println("Notification triggered");
        }

        return saved;
    }

    private boolean isBot(Long authorId) {
        return botRepository.existsById(authorId);
    }


}