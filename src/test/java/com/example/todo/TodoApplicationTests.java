package com.example.todo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfiguration
@ActiveProfiles("test")
class TodoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TodoRepository todoRepository;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void setUp() {
		todoRepository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void testGetAllTasks() throws Exception {
		mockMvc.perform(get("/api/tasks"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void testCreateTask() throws Exception {
		Task task = new Task();
		task.setName("Test Task");
		task.setDescription("This is a test task");

		mockMvc.perform(post("/api/tasks")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(task)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.name").value("Test Task"));
	}

	@Test
	void testDeleteTask() throws Exception {
		Task task = new Task();
		task.setName("Task to Delete");
		Task savedTask = todoRepository.save(task);

		mockMvc.perform(delete("/api/tasks/" + savedTask.getId()))
			.andExpect(status().isOk());
	}

	@Test
	void testGetCompletedTasks() throws Exception {
		mockMvc.perform(get("/api/tasks/completed/true"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}
}
