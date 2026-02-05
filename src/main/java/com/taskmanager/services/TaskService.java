package com.taskmanager.services;

import com.taskmanager.entities.Task;
import com.taskmanager.entities.User;
import com.taskmanager.repositories.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    public void saveTask(Task task) {
        taskRepository.save(task);
    }

    public List<Task> getTasksByUser(User user) {
        return taskRepository.findByUser(user);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    // 🔥 Stats
    public long countByStatus(User user, String status) {
        return taskRepository.countByUserAndStatus(user, status);
    }

    public long countOverdue(User user) {
        return taskRepository.countByUserAndDueDateBeforeAndStatusNot(
                user,
                LocalDate.now(),
                "Done"
        );
    }
}
