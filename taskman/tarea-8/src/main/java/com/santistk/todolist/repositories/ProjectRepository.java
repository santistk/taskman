package com.santistk.todolist.repositories;

import com.santistk.todolist.models.Project;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@Named
@ApplicationScoped
@Transactional(Transactional.TxType.REQUIRED)
public class ProjectRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public List<Project> findAll() {
        TypedQuery<Project> query = entityManager.createQuery("SELECT p FROM Project p ORDER BY p.createdAt DESC", Project.class);
        return query.getResultList();
    }
    
    public Optional<Project> findById(Long id) {
        Project project = entityManager.find(Project.class, id);
        return Optional.ofNullable(project);
    }
    
    public Project save(Project project) {
        System.out.println("ProjectRepository.save() - Iniciando guardado de proyecto: " + project.getName());
        System.out.println("ProjectRepository.save() - ID del proyecto: " + project.getId());
        
        if (project.getId() == null) {
            System.out.println("ProjectRepository.save() - Persistiendo nuevo proyecto");
            entityManager.persist(project);
            System.out.println("ProjectRepository.save() - Proyecto persistido con ID: " + project.getId());
        } else {
            System.out.println("ProjectRepository.save() - Actualizando proyecto existente");
            project = entityManager.merge(project);
            System.out.println("ProjectRepository.save() - Proyecto actualizado");
        }
        
        // Forzar el flush para asegurar que se guarde inmediatamente
        entityManager.flush();
        System.out.println("ProjectRepository.save() - Flush completado");
        
        return project;
    }
    
    public void delete(Long id) {
        Project project = entityManager.find(Project.class, id);
        if (project != null) {
            entityManager.remove(project);
        }
    }
    
    public List<Project> findByNameContaining(String name) {
        TypedQuery<Project> query = entityManager.createQuery(
            "SELECT p FROM Project p WHERE LOWER(p.name) LIKE LOWER(:name) ORDER BY p.createdAt DESC", 
            Project.class);
        query.setParameter("name", "%" + name + "%");
        return query.getResultList();
    }
    
    public List<Project> findByOwner(String owner) {
        TypedQuery<Project> query = entityManager.createQuery(
            "SELECT p FROM Project p WHERE LOWER(p.owner) LIKE LOWER(:owner) ORDER BY p.createdAt DESC", 
            Project.class);
        query.setParameter("owner", "%" + owner + "%");
        return query.getResultList();
    }
    
    public List<Project> findByStatus(Project.ProjectStatus status) {
        TypedQuery<Project> query = entityManager.createQuery(
            "SELECT p FROM Project p WHERE p.status = :status ORDER BY p.createdAt DESC", 
            Project.class);
        query.setParameter("status", status);
        return query.getResultList();
    }
    
    public boolean existsByName(String name) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Project p WHERE LOWER(p.name) = LOWER(:name)", 
            Long.class);
        query.setParameter("name", name);
        return query.getSingleResult() > 0;
    }
    
    public boolean existsByNameExcludingId(String name, Long excludeId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Project p WHERE LOWER(p.name) = LOWER(:name) AND p.id != :id", 
            Long.class);
        query.setParameter("name", name);
        query.setParameter("id", excludeId);
        return query.getSingleResult() > 0;
    }
}