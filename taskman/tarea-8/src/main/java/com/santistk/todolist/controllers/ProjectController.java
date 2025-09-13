package com.santistk.todolist.controllers;

import com.santistk.todolist.models.Project;
import com.santistk.todolist.services.ProjectService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class ProjectController implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Inject
    private ProjectService projectService;
    
    private List<Project> projects = new ArrayList<>();
    private Project selectedProject = new Project();
    private Project newProject = new Project();
    
    private String searchTerm = "";
    private Project.ProjectStatus statusFilter = null;
    
    private boolean showTasks = false;
    private Long selectedProjectId;
    
    @PostConstruct
    public void init() {
        loadProjects();
    }
    
    public void loadProjects() {
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            projects = projectService.findByNameOrOwner(searchTerm);
        } else if (statusFilter != null) {
            projects = projectService.findByStatus(statusFilter);
        } else {
            projects = projectService.findAll();
        }
    }
    
    public void search() {
        loadProjects();
    }
    
    public void clearSearch() {
        searchTerm = "";
        statusFilter = null;
        loadProjects();
    }
    
    public void prepareNewProject() {
        newProject = new Project();
        // Limpiar el formulario
        newProject.setName("");
        newProject.setOwner("");
        newProject.setDescription("");
        newProject.setStatus(Project.ProjectStatus.ACTIVE);
        newProject.setCreatedAt(java.time.LocalDateTime.now());
        newProject.setUpdatedAt(null);
    }
    
    public void prepareEditProject(Project project) {
        // Crear una copia del proyecto para edición
        selectedProject = new Project();
        selectedProject.setId(project.getId());
        selectedProject.setName(project.getName());
        selectedProject.setOwner(project.getOwner());
        selectedProject.setDescription(project.getDescription());
        selectedProject.setStatus(project.getStatus());
        selectedProject.setCreatedAt(project.getCreatedAt());
        selectedProject.setUpdatedAt(project.getUpdatedAt());
    }
    
    public void saveProject() {
        try {
            System.out.println("ProjectController.saveProject() - Iniciando guardado");
            System.out.println("ProjectController.saveProject() - newProject: " + (newProject != null ? "NO NULL" : "NULL"));
            
            if (newProject != null) {
                System.out.println("ProjectController.saveProject() - Nombre: " + newProject.getName());
                System.out.println("ProjectController.saveProject() - Propietario: " + newProject.getOwner());
                System.out.println("ProjectController.saveProject() - Estado: " + newProject.getStatus());
                
                // Asegurar que el createdAt esté establecido
                if (newProject.getCreatedAt() == null) {
                    newProject.setCreatedAt(java.time.LocalDateTime.now());
                }
                
                System.out.println("ProjectController.saveProject() - Llamando a projectService.save()");
                Project savedProject = projectService.save(newProject);
                System.out.println("ProjectController.saveProject() - Proyecto guardado con ID: " + savedProject.getId());
                
                loadProjects();
                addMessage("Éxito", "Proyecto guardado correctamente con ID: " + savedProject.getId());
            } else {
                System.out.println("ProjectController.saveProject() - newProject es NULL");
                addMessage("Error", "No se pudo guardar el proyecto: datos inválidos");
            }
        } catch (Exception e) {
            System.out.println("ProjectController.saveProject() - Error: " + e.getMessage());
            e.printStackTrace();
            addMessage("Error", "Error al guardar proyecto: " + e.getMessage());
        }
    }
    
    public void updateProject() {
        try {
            if (selectedProject != null && selectedProject.getId() != null) {
                // Actualizar el updatedAt si existe
                selectedProject.setUpdatedAt(java.time.LocalDateTime.now());
                projectService.save(selectedProject);
                loadProjects();
                addMessage("Éxito", "Proyecto actualizado correctamente");
            } else {
                addMessage("Error", "No se pudo actualizar el proyecto: datos inválidos");
            }
        } catch (Exception e) {
            addMessage("Error", "Error al actualizar proyecto: " + e.getMessage());
        }
    }
    
    public void deleteProject(Project project) {
        try {
            projectService.delete(project.getId());
            loadProjects();
            addMessage("Éxito", "Proyecto eliminado correctamente");
        } catch (Exception e) {
            addMessage("Error", e.getMessage());
        }
    }
    
    public void viewTasks(Project project) {
        selectedProjectId = project.getId();
        showTasks = true;
    }
    
    public void hideTasks() {
        showTasks = false;
        selectedProjectId = null;
    }
    
    public String getStatusLabel(Project.ProjectStatus status) {
        return switch (status) {
            case ACTIVE -> "Activo";
            case ON_HOLD -> "En Pausa";
            case DONE -> "Completado";
        };
    }
    
    public String getStatusStyle(Project.ProjectStatus status) {
        return switch (status) {
            case ACTIVE -> "badge-success";
            case ON_HOLD -> "badge-warning";
            case DONE -> "badge-info";
        };
    }
    
    public String formatCreatedAt(Project project) {
        if (project.getCreatedAt() != null) {
            return project.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        return "";
    }
    
    private void addMessage(String severity, String message) {
        FacesMessage.Severity messageSeverity = "Error".equals(severity) ? 
            FacesMessage.SEVERITY_ERROR : FacesMessage.SEVERITY_INFO;
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(messageSeverity, severity, message));
    }
    
    // Getters y Setters
    public List<Project> getProjects() {
        return projects;
    }
    
    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }
    
    public Project getSelectedProject() {
        return selectedProject;
    }
    
    public void setSelectedProject(Project selectedProject) {
        this.selectedProject = selectedProject;
    }
    
    public Project getNewProject() {
        return newProject;
    }
    
    public void setNewProject(Project newProject) {
        this.newProject = newProject;
    }
    
    public String getSearchTerm() {
        return searchTerm;
    }
    
    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }
    
    public Project.ProjectStatus getStatusFilter() {
        return statusFilter;
    }
    
    public void setStatusFilter(Project.ProjectStatus statusFilter) {
        this.statusFilter = statusFilter;
    }
    
    public boolean isShowTasks() {
        return showTasks;
    }
    
    public void setShowTasks(boolean showTasks) {
        this.showTasks = showTasks;
    }
    
    public Long getSelectedProjectId() {
        return selectedProjectId;
    }
    
    public void setSelectedProjectId(Long selectedProjectId) {
        this.selectedProjectId = selectedProjectId;
    }
    
    public Project.ProjectStatus[] getStatusOptions() {
        return Project.ProjectStatus.values();
    }
    
    public int getTotalProjectsCount() {
        return projects != null ? projects.size() : 0;
    }
    
    public int getActiveProjectsCount() {
        if (projects == null) return 0;
        return (int) projects.stream()
                .filter(p -> p.getStatus() == Project.ProjectStatus.ACTIVE)
                .count();
    }
    
    public int getCompletedProjectsCount() {
        if (projects == null) return 0;
        return (int) projects.stream()
                .filter(p -> p.getStatus() == Project.ProjectStatus.DONE)
                .count();
    }
}
