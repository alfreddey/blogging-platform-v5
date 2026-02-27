package com.example.demo.service;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Post;
import com.example.demo.repository.PostRepository;
import com.example.demo.service.interfaces.PostService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@CacheConfig(cacheNames = "posts")
public class MongoPostService implements PostService {
    private final PostRepository postRepository;

    public MongoPostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Async
    @Override
    public CompletableFuture<List<Post>> getAll(int page, int size, String sortBy) {
        var pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        var posts = postRepository.findAll(pageable).getContent();
        return CompletableFuture.completedFuture(posts);
    }

    @Async
    @Cacheable
    @Override
    public CompletableFuture<Post> getById(String postId) {
        var post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        return CompletableFuture.completedFuture(post);
    }

    @Async
    @CachePut(key = "#result.id")
    @Transactional
    @Override
    public CompletableFuture<Post> create(Post post) {
        return CompletableFuture.completedFuture(postRepository.save(post));
    }

    @Async
    @CacheEvict(key = "#postId")
    @Transactional
    @Override
    public CompletableFuture<Void> delete(String postId) {
        postRepository.deleteById(postId);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    @CachePut(key = "#postId")
    @Transactional
    @Override
    public CompletableFuture<Post> updatePostContent(String postId, String content) {
        var updatedPost = postRepository.updatePostContent(postId, content);
        return CompletableFuture.completedFuture(updatedPost);
    }

    @Async
    @Cacheable(key = "#title")
    @Override
    public CompletableFuture<Post> findByTitle(String title) {
        var post = postRepository.findByTitle(title);
        if (post != null) {
            return CompletableFuture.completedFuture(post);
        }
        throw new ResourceNotFoundException("Post not found with title: " + title);
    }
}