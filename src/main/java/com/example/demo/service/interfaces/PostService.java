package com.example.demo.service.interfaces;

import com.example.demo.model.Post;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface PostService {
    CompletableFuture<Post> getById(String postId);
    CompletableFuture<List<Post>> getAll(int page, int size, String sortBy);
    CompletableFuture<Post> create(Post post);
    CompletableFuture<Void> delete(String id);
    CompletableFuture<Post> updatePostContent(String id, String content);
    CompletableFuture<Post> findByTitle(String title);
}
