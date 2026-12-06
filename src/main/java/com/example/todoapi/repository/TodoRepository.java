package com.example.todoapi.repository;

import com.example.todoapi.model.Todo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findAllByOrderByIdAsc();

    List<Todo> findByCompletedOrderByIdAsc(boolean completed);
}
