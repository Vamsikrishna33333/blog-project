package com.example.blog.service;

import com.example.blog.dto.PostRequest;
import com.example.blog.entity.Post;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostServiceTest {

	@Mock
	private PostRepository postRepository;

	@InjectMocks
	private PostServiceImpl postService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void createPost_savesAndReturns() {
		PostRequest req = new PostRequest();
		req.setTitle("Title");
		req.setContent("Content");
		req.setAuthor("Author");

		Post saved = new Post("Title", "Content", "Author");
		saved.setId(1L);

		when(postRepository.save(any(Post.class))).thenReturn(saved);

		var resp = postService.createPost(req);
		assertNotNull(resp);
		assertEquals(1L, resp.getId());
		assertEquals("Title", resp.getTitle());
		verify(postRepository, times(1)).save(any(Post.class));
	}

	@Test
	void getPost_byId_whenMissing_throws() {
		when(postRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> postService.getPostById(1L));
	}
}