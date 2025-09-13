package com.santistk.todolist.repositories;

import com.santistk.todolist.models.Task;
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
public class TaskRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public List<Task> findAll() {
        TypedQuery<Task> query = entityManager.createQuery("SELECT t FROM Task t ORDER BY t.createdAt DESC", Task.class);
        return query.getResultList();
    }
    
    public Optional<Task> findById(Long id) {
        Task task = entityManager.find(Task.class, id);
        return Optional.ofNullable(task);
    }
    
    public Task save(Task task) {
        if (task.getId() == null) {
            entityManager.persist(task);
        } else {
            task = entityManager.merge(task);
        }
        return task;
    }
    
    public void delete(Long id) {
        Task task = entityManager.find(Task.class, id);
        if (task != null) {
            entityManager.remove(task);
        }
    }
    
    public List<Task> findByProjectId(Long projectId) {
        TypedQuery<Task> query = entityManager.createQuery(
            "SELECT t FROM Task t WHERE t.projectId = :projectId ORDER BY t.createdAt DESC", 
            Task.class);
        query.setParameter("projectId", projectId);
        return query.getResultList();
    }
    
    public List<Task> findByProjectIdAndPriority(Long projectId, Task.TaskPriority priority) {
        TypedQuery<Task> query = entityManager.createQuery(
            "SELECT t FROM Task t WHERE t.projectId = :projectId AND t.priority = :priority ORDER BY t.createdAt DESC", 
            Task.class);
        query.setParameter("projectId", projectId);
        query.setParameter("priority", priority);
        return query.getResultList();
    }
    
    public List<Task> findByProjectIdAndDone(Long projectId, boolean done) {
        TypedQuery<Task> query = entityManager.createQuery(
            "SELECT t FROM Task t WHERE t.projectId = :projectId AND t.done = :done ORDER BY t.createdAt DESC", 
            Task.class);
        query.setParameter("projectId", projectId);
        query.setParameter("done", done);
        return query.getResultList();
    }
    
    public long countByProjectId(Long projectId) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(t) FROM Task t WHERE t.projectId = :projectId", 
            Long.class);
        query.setParameter("projectId", projectId);
        return query.getSingleResult();
    }
    
    public long countByProjectIdAndDone(Long projectId, boolean done) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(t) FROM Task t WHERE t.projectId = :projectId AND t.done = :done", 
            Long.class);
        query.setParameter("projectId", projectId);
        query.setParameter("done", done);
        return query.getSingleResult();
    }
    
    public List<Task> findPendingByProjectId(Long projectId) {
        return findByProjectIdAndDone(projectId, false);
    }
    
    public List<Task> findCompletedByProjectId(Long projectId) {
        return findByProjectIdAndDone(projectId, true);
    }
    
    public long countPendingByProjectId(Long projectId) {
        return countByProjectIdAndDone(projectId, false);
    }
    
    public long countCompletedByProjectId(Long projectId) {
        return countByProjectIdAndDone(projectId, true);
    }
    
    public void deleteByProjectId(Long projectId) {
        TypedQuery<Task> query = entityManager.createQuery(
            "SELECT t FROM Task t WHERE t.projectId = :projectId", 
            Task.class);
        query.setParameter("projectId", projectId);
        List<Task> tasks = query.getResultList();
        for (Task task : tasks) {
            entityManager.remove(task);
        }
    }
}