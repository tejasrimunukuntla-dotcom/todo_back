package com.example.todo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TodoRepository todoRepository;

    @GetMapping
    public ResponseEntity<List<Task>> getTasks() {
        List<Task> tasks = todoRepository.findAll();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Optional<Task> task = todoRepository.findById(id);
        return task.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Task> addTask(@RequestBody Task task) {
        if (task.getName() == null || task.getName().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Task savedTask = todoRepository.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task taskDetails) {
        Optional<Task> existingTask = todoRepository.findById(id);
        if (existingTask.isPresent()) {
            Task task = existingTask.get();
            if (taskDetails.getName() != null) {
                task.setName(taskDetails.getName());
            }
            if (taskDetails.getDescription() != null) {
                task.setDescription(taskDetails.getDescription());
            }
            task.setCompleted(taskDetails.isCompleted());
            Task updatedTask = todoRepository.save(task);
            return ResponseEntity.ok(updatedTask);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            return ResponseEntity.ok("Task Deleted Successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Task Not Found");
    }

    @GetMapping("/completed/true")
    public ResponseEntity<List<Task>> getCompletedTasks() {
        List<Task> tasks = todoRepository.findByCompleted(true);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/pending/true")
    public ResponseEntity<List<Task>> getPendingTasks() {
        List<Task> tasks = todoRepository.findByCompleted(false);
        return ResponseEntity.ok(tasks);
    }

    // @GetMapping("/add")   // 👈 add here
    // public String addSample() {
    //     Task t = new Task();
    //     t.setName("Study");
    //     t.setDescription("Prepare for exam");
    //     t.setCompleted(false);
    //     // t.setName("Test Task");
    //     // t.setDescription("Testing");
    //     // t.setCompleted(false);
    //     todoRepository.save(t);
    //     return "Added";
    // }

}

