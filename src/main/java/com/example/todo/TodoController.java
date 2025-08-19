package com.example.todo;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;
@RestController
@RequestMapping("/api/todos")
@CrossOrigin // enables easy testing from browser if needed
public class TodoController {
    private final TodoRepository repo;


    public TodoController(TodoRepository repo) {
        this.repo = repo;
    }


    @GetMapping
    public List<Todo> all() {
        return repo.findAll();
    }


    @GetMapping("/{id}")
    public Todo one(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo create(@RequestBody Todo body) {
        if (body.getTitle() == null || body.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        body.setId(null); // ensure new entity
        return repo.save(body);
    }


    @PutMapping("/{id}")
    public Todo update(@PathVariable Long id, @RequestBody Todo body) {
        Todo existing = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));
        if (body.getTitle() != null && !body.getTitle().isBlank()) {
            existing.setTitle(body.getTitle());
        }
        existing.setCompleted(body.isCompleted());
        return repo.save(existing);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
        repo.deleteById(id);
    }
}