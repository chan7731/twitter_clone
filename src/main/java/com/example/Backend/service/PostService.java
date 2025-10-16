package com.example.Backend.service;

import com.example.Backend.dto.PostRequest;
import com.example.Backend.dto.PostResponse;
import com.example.Backend.entity.Post;
import com.example.Backend.entity.User;
import com.example.Backend.exception.ResourceNotFoundException;
import com.example.Backend.exception.UnauthorizedException;
import com.example.Backend.repository.PostRepository;
import com.example.Backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostResponse createPost(PostRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다."));

        Post post = new Post();
        post.setContent(request.getContent());
        post.setAuthor(author);

        Post savedPost = postRepository.save(post);
        return PostResponse.from(savedPost);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<PostResponse> getPosts(Pageable pageable) {
        return postRepository.findAll(pageable)
                .map(PostResponse::from);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public PostResponse getPost(Long postId) {
        Post post = postRepository.findByIdWithAuthorAndLikes(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다."));

        return PostResponse.from(post);
    }

    public PostResponse updatePost(Long postId, PostRequest request, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다."));

        if (!post.getAuthor().getUsername().equals(username)) {
            throw new UnauthorizedException("게시물을 수정할 권한이 없습니다.");
        }

        post.setContent(request.getContent());
        Post updatedPost = postRepository.save(post);

        return PostResponse.from(updatedPost);
    }

    public void deletePost(Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다."));

        if (!post.getAuthor().getUsername().equals(username)) {
            throw new UnauthorizedException("게시물을 삭제할 권한이 없습니다.");
        }

        postRepository.delete(post);
    }
}
