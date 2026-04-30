package com.siddhesh.ripple.post_service.service;

import com.siddhesh.ripple.post_service.auth.UserContextHolder;
import com.siddhesh.ripple.post_service.clients.ConnectionClients;
import com.siddhesh.ripple.post_service.dto.PersonDto;
import com.siddhesh.ripple.post_service.dto.PostCreateRequestDto;
import com.siddhesh.ripple.post_service.dto.PostDto;
import com.siddhesh.ripple.post_service.entities.Post;
import com.siddhesh.ripple.post_service.event.PostCreatedEvent;
import com.siddhesh.ripple.post_service.exception.ResourceNotFoundException;
import com.siddhesh.ripple.post_service.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final ModelMapper modelMapper;
    private final PostRepository postRepository;
    private final ConnectionClients connectionClients;
    private final KafkaTemplate<Long, PostCreatedEvent> kafkaTemplate;

    public PostDto createPost(PostCreateRequestDto postDto) {
       Long userId = UserContextHolder.getCurrentUserId();
        Post post = modelMapper.map(postDto, Post.class);
        post.setUserId(userId);
        Post savedPost = postRepository.save(post);

        PostCreatedEvent postCreatedEvent = PostCreatedEvent.builder()
                .postId(savedPost.getId())
                .creatorId(savedPost.getUserId())
                .content(savedPost.getContent())
                .build();
        kafkaTemplate.send("post-created-topic", postCreatedEvent);

        return modelMapper.map(savedPost, PostDto.class);
    }

    public PostDto getPostById(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow(
                () -> new ResourceNotFoundException("Post with id " + postId + " not found")
        );

        return modelMapper.map(post, PostDto.class);
    }

    public List<PostDto> getAllPostsOfUser(Long userId) {
        List<Post> posts = postRepository.findByUserId(userId);
        return posts.stream().map((post) -> modelMapper.map(post, PostDto.class)).toList();
    }
}
