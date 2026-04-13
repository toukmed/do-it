package com.toukrichte.doitapi.controller;

import com.toukrichte.doitapi.dto.TodoOccurrenceResponse;
import com.toukrichte.doitapi.dto.TodoRequest;
import com.toukrichte.doitapi.dto.TodoResponse;
import com.toukrichte.doitapi.entity.TodoStatus;
import com.toukrichte.doitapi.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;


    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos() {
        return ResponseEntity.ok(todoService.getAllTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id) {
        return ResponseEntity.ok(todoService.getTodoById(id));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody TodoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.createTodo(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(@PathVariable Long id,
                                                    @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.ok(todoService.updateTodo(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TodoResponse> updateTodoStatus(@PathVariable Long id,
                                                          @RequestBody Map<String, String> body) {
        TodoStatus status = TodoStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(todoService.updateTodoStatus(id, status));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoResponse> markTodoCompleted(@PathVariable Long id) {
        return ResponseEntity.ok(todoService.markTodoCompleted(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{todoId}/occurrences/{occurrenceId}/status")
    public ResponseEntity<TodoResponse> updateOccurrenceStatus(
            @PathVariable Long todoId,
            @PathVariable Long occurrenceId,
            @RequestBody Map<String, String> body) {
        TodoStatus status = TodoStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(todoService.updateOccurrenceStatus(todoId, occurrenceId, status));
    }

    @GetMapping("/{id}/occurrences")
    public ResponseEntity<List<TodoOccurrenceResponse>> getTodoOccurrences(@PathVariable Long id) {
        return ResponseEntity.ok(todoService.getTodoOccurrences(id));
    }

    @PostMapping("/{todoId}/labels/{labelId}")
    public ResponseEntity<Void> attachLabelToTodo(@PathVariable Long todoId, @PathVariable Long labelId) {
        todoService.attachLabelToTodo(todoId, labelId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{todoId}/labels/{labelId}")
    public ResponseEntity<Void> detachLabelFromTodo(@PathVariable Long todoId, @PathVariable Long labelId) {
        todoService.detachLabelFromTodo(todoId, labelId);
        return ResponseEntity.noContent().build();
    }
}
