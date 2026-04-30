package com.siddhesh.ripple.post_service.controller;

import com.siddhesh.ripple.post_service.service.PostLikesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/likes")
@RequiredArgsConstructor
public class PostLikesController {

    private final PostLikesService postLikesService;

    @PostMapping("/{postId}")
    ResponseEntity<Void>likePost(@PathVariable Long postId) {
        postLikesService.likePost(postId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{postId}")
    ResponseEntity<Void>unLikePost(@PathVariable Long postId) {
        postLikesService.unLikePost(postId);
        return ResponseEntity.noContent().build();
    }

}
