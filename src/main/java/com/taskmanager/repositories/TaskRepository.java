package com.taskmanager.repositories;

import com.taskmanager.entities.Task;
import com.taskmanager.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUser(User user);

    long countByUserAndStatus(User user, String status);

    long countByUserAndDueDateBeforeAndStatusNot(User user, LocalDate date, String status);
}
