package com.santistk.todolist.services;

import com.santistk.todolist.models.Task;
import com.santistk.todolist.repositories.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Named
@ApplicationScoped
public class TaskService {
    
    @Inject
    private TaskRepository taskRepository;
    
    public List<Task> findAll() {
        return taskRepository.findAll();
    }
    
    public List<Task> findByProjectId(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }
    
    public List<Task> findPendingByProjectId(Long projectId) {
        return taskRepository.findPendingByProjectId(projectId);
    }
    
    public List<Task> findCompletedByProjectId(Long projectId) {
        return taskRepository.findCompletedByProjectId(projectId);
    }
    
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }
    
    public Task save(Task task) {
        validateTask(task);
        return taskRepository.save(task);
    }
    
    public Task toggleCompletion(Long taskId) {
        Optional<Task> taskOpt = taskRepository.findById(taskId);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setDone(!task.isDone());
            return taskRepository.save(task);
        }
        throw new IllegalArgumentException("Tarea no encontrada con ID: " + taskId);
    }
    
    public boolean delete(Long id) {
        taskRepository.delete(id);
        return true;
    }
    
    public void deleteByProjectId(Long projectId) {
        taskRepository.deleteByProjectId(projectId);
    }
    
    public long countByProjectId(Long projectId) {
        return taskRepository.countByProjectId(projectId);
    }
    
    public long countPendingByProjectId(Long projectId) {
        return taskRepository.countPendingByProjectId(projectId);
    }
    
    public long countCompletedByProjectId(Long projectId) {
        return taskRepository.countCompletedByProjectId(projectId);
    }
    
    public List<Task> findByPriority(Task.TaskPriority priority) {
        return taskRepository.findAll().stream()
                .filter(task -> task.getPriority().equals(priority))
                .toList();
    }
    
    public List<Task> findByPriorityAndProjectId(Task.TaskPriority priority, Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .filter(task -> task.getPriority().equals(priority))
                .toList();
    }
    
    public List<Task> findOverdueTasks(Long projectId) {
        LocalDate today = LocalDate.now();
        return taskRepository.findByProjectId(projectId).stream()
                .filter(task -> !task.isDone() && task.getDueDate() != null && task.getDueDate().isBefore(today))
                .toList();
    }
    
    public boolean isOverdue(Task task) {
        return !task.isDone() && task.getDueDate() != null && task.getDueDate().isBefore(LocalDate.now());
    }
    
    private void validateTask(Task task) {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("El título de la tarea es obligatorio");
        }
        
        if (task.getProjectId() == null) {
            throw new IllegalArgumentException("El ID del proyecto es obligatorio");
        }
        
        if (task.getDueDate() != null && task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a hoy");
        }
    }
}
