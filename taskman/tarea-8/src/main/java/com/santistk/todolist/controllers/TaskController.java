package com.santistk.todolist.controllers;

import com.santistk.todolist.models.Task;
import com.santistk.todolist.services.TaskService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class TaskController implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Inject
    private TaskService taskService;
    
    private List<Task> tasks = new ArrayList<>();
    private Task selectedTask = new Task();
    private Task newTask = new Task();
    
    private Long currentProjectId;
    private Task.TaskPriority priorityFilter = null;
    
    @PostConstruct
    public void init() {
        if (currentProjectId != null) {
            loadTasks();
        }
    }
    
    public void loadTasks() {
        if (currentProjectId != null) {
            if (priorityFilter != null) {
                tasks = taskService.findByPriorityAndProjectId(priorityFilter, currentProjectId);
            } else {
                tasks = taskService.findByProjectId(currentProjectId);
            }
        }
    }
    
    public void prepareNewTask() {
        newTask = new Task();
        newTask.setProjectId(currentProjectId);
        newTask.setTitle("");
        newTask.setNotes("");
        newTask.setPriority(Task.TaskPriority.MEDIUM);
        newTask.setDueDate(LocalDate.now().plusDays(7)); // Fecha por defecto: 7 días
        newTask.setDone(false);
    }
    
    public void prepareEditTask(Task task) {
        selectedTask = task;
    }
    
    public void saveTask() {
        try {
            taskService.save(newTask);
            loadTasks();
            addMessage("Éxito", "Tarea guardada correctamente");
        } catch (Exception e) {
            addMessage("Error", e.getMessage());
        }
    }
    
    public void updateTask() {
        try {
            taskService.save(selectedTask);
            loadTasks();
            addMessage("Éxito", "Tarea actualizada correctamente");
        } catch (Exception e) {
            addMessage("Error", e.getMessage());
        }
    }
    
    public void toggleCompletion(Task task) {
        try {
            taskService.toggleCompletion(task.getId());
            loadTasks();
            addMessage("Éxito", "Estado de la tarea actualizado");
        } catch (Exception e) {
            addMessage("Error", e.getMessage());
        }
    }
    
    public void deleteTask(Task task) {
        try {
            taskService.delete(task.getId());
            loadTasks();
            addMessage("Éxito", "Tarea eliminada correctamente");
        } catch (Exception e) {
            addMessage("Error", e.getMessage());
        }
    }
    
    public void filterByPriority() {
        loadTasks();
    }
    
    public void clearPriorityFilter() {
        priorityFilter = null;
        loadTasks();
    }
    
    public boolean isOverdue(Task task) {
        return taskService.isOverdue(task);
    }
    
    public String getPriorityLabel(Task.TaskPriority priority) {
        return switch (priority) {
            case LOW -> "Baja";
            case MEDIUM -> "Media";
            case HIGH -> "Alta";
        };
    }
    
    public String getPriorityStyle(Task.TaskPriority priority) {
        return switch (priority) {
            case LOW -> "badge-info";
            case MEDIUM -> "badge-warning";
            case HIGH -> "badge-danger";
        };
    }
    
    public String getTaskRowStyle(Task task) {
        return isOverdue(task) ? "row-danger" : "";
    }
    
    public String formatDueDate(Task task) {
        if (task.getDueDate() != null) {
            return task.getDueDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return "";
    }
    
    public String formatCreatedAt(Task task) {
        if (task.getCreatedAt() != null) {
            return task.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        return "";
    }
    
    public String formatUpdatedAt(Task task) {
        if (task.getUpdatedAt() != null) {
            return task.getUpdatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        return "";
    }
    
    public long getTaskCount() {
        return currentProjectId != null ? taskService.countByProjectId(currentProjectId) : 0;
    }
    
    public long getPendingTaskCount() {
        return currentProjectId != null ? taskService.countPendingByProjectId(currentProjectId) : 0;
    }
    
    public long getCompletedTaskCount() {
        return currentProjectId != null ? taskService.countCompletedByProjectId(currentProjectId) : 0;
    }
    
    private void addMessage(String severity, String message) {
        FacesMessage.Severity messageSeverity = "Error".equals(severity) ? 
            FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO;
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(messageSeverity, severity, message));
    }
    
    // Getters y Setters
    public List<Task> getTasks() {
        return tasks;
    }
    
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
    
    public Task getSelectedTask() {
        return selectedTask;
    }
    
    public void setSelectedTask(Task selectedTask) {
        this.selectedTask = selectedTask;
    }
    
    public Task getNewTask() {
        return newTask;
    }
    
    public void setNewTask(Task newTask) {
        this.newTask = newTask;
    }
    
    public Long getCurrentProjectId() {
        return currentProjectId;
    }
    
    public void setCurrentProjectId(Long currentProjectId) {
        this.currentProjectId = currentProjectId;
    }
    
    public Task.TaskPriority getPriorityFilter() {
        return priorityFilter;
    }
    
    public void setPriorityFilter(Task.TaskPriority priorityFilter) {
        this.priorityFilter = priorityFilter;
    }
    
    public Task.TaskPriority[] getPriorityOptions() {
        return Task.TaskPriority.values();
    }
}
