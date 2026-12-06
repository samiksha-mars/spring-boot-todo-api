package com.example.todoapi.service;

import com.example.todoapi.dto.TodoRequest;
import com.example.todoapi.dto.TodoResponse;
import com.example.todoapi.exception.TodoNotFoundException;
import com.example.todoapi.model.Todo;
import com.example.todoapi.repository.TodoRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> findAll(Boolean completed) {
        List<Todo> todos = completed == null
                ? repository.findAllByOrderByIdAsc()
                : repository.findByCompletedOrderByIdAsc(completed);
        return todos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse findById(Long id) {
        return toResponse(findTodo(id));
    }

    @Transactional
    public TodoResponse create(TodoRequest request) {
        Instant now = Instant.now();
        Todo todo = new Todo();
        applyRequest(todo, request);
        todo.setCreatedAt(now);
        todo.setUpdatedAt(now);
        return toResponse(repository.save(todo));
    }

    @Transactional
    public TodoResponse update(Long id, TodoRequest request) {
        Todo todo = findTodo(id);
        applyRequest(todo, request);
        todo.setUpdatedAt(Instant.now());
        return toResponse(todo);
    }

    @Transactional
    public TodoResponse setCompleted(Long id, boolean completed) {
        Todo todo = findTodo(id);
        todo.setCompleted(completed);
        todo.setUpdatedAt(Instant.now());
        return toResponse(todo);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findTodo(id));
    }

    private Todo findTodo(Long id) {
        return repository.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
    }

    /** PUT replaces the whole todo, so an omitted {@code completed} means false. */
    private static void applyRequest(Todo todo, TodoRequest request) {
        todo.setTitle(request.title());
        todo.setDescription(request.description());
        todo.setCompleted(Boolean.TRUE.equals(request.completed()));
    }

    private TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}
