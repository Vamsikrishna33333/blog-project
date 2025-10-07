package com.example.blog.service;

import com.example.blog.dto.PostRequest;
import com.example.blog.dto.PostResponse;
import com.example.blog.entity.Post;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

	private final PostRepository postRepository;

	public PostServiceImpl(PostRepository repo) {
		this.postRepository = repo;
	}

	@Override
	public PostResponse createPost(PostRequest request) {
		Post p = new Post(request.getTitle(), request.getContent(), request.getAuthor());
		Post saved = postRepository.save(p);
		return toDto(saved);
	}

	@Override
	public PostResponse getPostById(Long id) {
		Post p = postRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
		return toDto(p);
	}

	@Override
	public Page<PostResponse> getAllPosts(Pageable pageable) {
		return postRepository.findAll(pageable).map(this::toDto);
	}

	@Override
	public PostResponse updatePost(Long id, PostRequest request) {
		Post p = postRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
		p.setTitle(request.getTitle());
		p.setContent(request.getContent());
		p.setAuthor(request.getAuthor());
		Post updated = postRepository.save(p);
		return toDto(updated);
	}

	@Override
	public void deletePost(Long id) {
		Post p = postRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found with id " + id));
		postRepository.delete(p);
	}

	private PostResponse toDto(Post p) {
		PostResponse r = new PostResponse();
		r.setId(p.getId());
		r.setTitle(p.getTitle());
		r.setContent(p.getContent());
		r.setAuthor(p.getAuthor());
		r.setCreatedAt(p.getCreatedAt());
		return r;
	}
}