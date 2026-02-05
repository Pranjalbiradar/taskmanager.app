package com.taskmanager.controllers;

import com.taskmanager.entities.Task;
import com.taskmanager.entities.User;
import com.taskmanager.services.TaskService;
import com.taskmanager.services.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    // Dashboard - show logged-in user's tasks only
    @GetMapping
    public String viewTasks(Model model) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);

        model.addAttribute("tasks", taskService.getTasksByUser(user));
        return "Dashboard";
    }

    // Show Add Task Page
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("task", new Task());
        return "AddTask";
    }

    // Save New Task
    @PostMapping
    public String saveTask(@ModelAttribute("task") Task task) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.findByUsername(username);

        task.setUser(user);  // Assign task to logged-in user

        taskService.saveTask(task);
        return "redirect:/tasks";
    }

    // Show Edit Task Page
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        Task task = taskService.getTaskById(id);

        // Security: block access if task is not user's
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User loggedUser = userService.findByUsername(username);
        if (!task.getUser().getId().equals(loggedUser.getId())) {
            return "redirect:/tasks";  // or access-denied
        }

        model.addAttribute("task", task);
        return "EditTask";
    }

    // Update Task
    @PostMapping("/update/{id}")
    public String updateTask(@PathVariable Long id, @ModelAttribute("task") Task task) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User loggedUser = userService.findByUsername(username);

        // Ensure user owns the task
        Task oldTask = taskService.getTaskById(id);
        if (!oldTask.getUser().getId().equals(loggedUser.getId())) {
            return "redirect:/tasks";
        }

        task.setId(id);
        task.setUser(loggedUser);  // keep owner same

        taskService.saveTask(task);
        return "redirect:/tasks";
    }

    // Delete Task
    @PostMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User loggedUser = userService.findByUsername(username);

        Task task = taskService.getTaskById(id);

        if (!task.getUser().getId().equals(loggedUser.getId())) {
            return "redirect:/tasks";
        }

        taskService.deleteTask(id);
        return "redirect:/tasks";
    }
}
