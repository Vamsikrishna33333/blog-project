package com.example.blog.service;

import com.example.blog.dto.PostRequest;
import com.example.blog.dto.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostService {
	PostResponse createPost(PostRequest request);

	PostResponse getPostById(Long id);

	Page<PostResponse> getAllPosts(Pageable pageable);

	PostResponse updatePost(Long id, PostRequest request);

	void deletePost(Long id);
}