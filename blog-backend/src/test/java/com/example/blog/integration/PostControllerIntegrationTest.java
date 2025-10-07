package com.example.blog.integration;

import com.example.blog.dto.PostRequest;
import com.example.blog.repository.PostRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerIntegrationTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private ObjectMapper mapper;

	@BeforeEach
	void setup() {
		postRepository.deleteAll();
	}

	@Test
	void createAndGetPost_flow() throws Exception {
		PostRequest req = new PostRequest();
		req.setTitle("Integration Title");
		req.setContent("Integration Content");
		req.setAuthor("Tester");

		// create
		String json = mapper.writeValueAsString(req);
		mvc.perform(post("/api/v1/posts").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.title").value("Integration Title"));

		// list -> should contain the post
		mvc.perform(get("/api/v1/posts")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].author").value("Tester"));
	}

	@Test
	void updateAndDelete_flow() throws Exception {
		// create directly via repository
		var post = postRepository.save(new com.example.blog.entity.Post("T", "C", "A"));
		PostRequest req = new PostRequest();
		req.setTitle("Updated Title");
		req.setContent("Updated Content");
		req.setAuthor("NewAuthor");

		String json = mapper.writeValueAsString(req);
		// update
		mvc.perform(put("/api/v1/posts/" + post.getId()).contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated Title"));

		// delete
		mvc.perform(delete("/api/v1/posts/" + post.getId())).andExpect(status().isNoContent());

		// verify not found
		mvc.perform(get("/api/v1/posts/" + post.getId())).andExpect(status().isNotFound());
	}
}