package com.santistk.todolist.services;

import com.santistk.todolist.models.Project;
import com.santistk.todolist.repositories.ProjectRepository;
import com.santistk.todolist.repositories.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;
import java.util.Optional;

@Named
@ApplicationScoped
public class ProjectService {
    
    @Inject
    private ProjectRepository projectRepository;
    
    @Inject
    private TaskRepository taskRepository;
    
    public List<Project> findAll() {
        return projectRepository.findAll();
    }
    
    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }
    
    public Project save(Project project) {
        validateProject(project);
        return projectRepository.save(project);
    }
    
    public void delete(Long id) {
        // Eliminar todas las tareas del proyecto primero
        taskRepository.deleteByProjectId(id);
        projectRepository.delete(id);
    }
    
    public boolean isNameUnique(String name) {
        return !projectRepository.existsByName(name);
    }
    
    public boolean isNameUniqueExcludingId(String name, Long excludeId) {
        return !projectRepository.existsByNameExcludingId(name, excludeId);
    }
    
    public long getTaskCount(Long projectId) {
        return taskRepository.countByProjectId(projectId);
    }
    
    public long getPendingTaskCount(Long projectId) {
        return taskRepository.countPendingByProjectId(projectId);
    }
    
    public long getCompletedTaskCount(Long projectId) {
        return taskRepository.countCompletedByProjectId(projectId);
    }
    
    public List<Project> findByStatus(Project.ProjectStatus status) {
        return projectRepository.findAll().stream()
                .filter(p -> p.getStatus().equals(status))
                .toList();
    }
    
    public List<Project> findByNameOrOwner(String searchTerm) {
        String searchLower = searchTerm.toLowerCase();
        return projectRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(searchLower) ||
                           p.getOwner().toLowerCase().contains(searchLower))
                .toList();
    }
    
    private void validateProject(Project project) {
        if (project.getName() == null || project.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proyecto es obligatorio");
        }
        
        if (project.getOwner() == null || project.getOwner().trim().isEmpty()) {
            throw new IllegalArgumentException("El propietario del proyecto es obligatorio");
        }
        
        // Validar nombre único
        if (project.getId() == null) {
            // Nuevo proyecto
            if (!isNameUnique(project.getName())) {
                throw new IllegalArgumentException("Ya existe un proyecto con ese nombre");
            }
        } else {
            // Proyecto existente
            if (!isNameUniqueExcludingId(project.getName(), project.getId())) {
                throw new IllegalArgumentException("Ya existe un proyecto con ese nombre");
            }
        }
    }
}


