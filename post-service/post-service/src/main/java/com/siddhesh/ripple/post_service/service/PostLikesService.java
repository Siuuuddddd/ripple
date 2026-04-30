package com.siddhesh.ripple.post_service.service;

import com.siddhesh.ripple.post_service.auth.UserContextHolder;
import com.siddhesh.ripple.post_service.entities.Post;
import com.siddhesh.ripple.post_service.entities.PostLike;
import com.siddhesh.ripple.post_service.event.PostLikedEvent;
import com.siddhesh.ripple.post_service.exception.BadRequestException;
import com.siddhesh.ripple.post_service.exception.ResourceNotFoundException;
import com.siddhesh.ripple.post_service.repository.PostLikeRepository;
import com.siddhesh.ripple.post_service.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostLikesService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final KafkaTemplate<Long, PostLikedEvent> kafkaTemplate;

    public void likePost(Long postId) {
        Long userId = UserContextHolder.getCurrentUserId();
        Post post = postRepository.findById(postId).orElseThrow(() -> new ResourceNotFoundException("Post with id:" + postId + " not found"));

        boolean alreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId,postId);
        if (alreadyLiked) {
            throw new BadRequestException("Cannot like the same post twice");
        }
        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLikeRepository.save(postLike);
        log.info("Liked post with id:{}", postLike.getPostId());

        PostLikedEvent postLikedEvent = PostLikedEvent.builder()
                .postId(postId)
                .likedByUserId(userId)
                .creatorId(post.getUserId())
                .build();

        kafkaTemplate.send("post-liked-topic", postId, postLikedEvent);

    }

    public void unLikePost(Long postId) {
        Long userId = UserContextHolder.getCurrentUserId();
        boolean exists = postRepository.existsById(postId);
        if (!exists) {
            throw new ResourceNotFoundException("Post with id:" + postId + " not found");
        }

        boolean alreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId,postId);
        if (alreadyLiked) {
            throw new BadRequestException("Cannot like the same post twice");
        }
        postLikeRepository.deleteByUserIdAndPostId(userId,postId);


    }
}