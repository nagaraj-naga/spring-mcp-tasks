package in.consistentapp.tasks.service;

import in.consistentapp.tasks.model.Task;
import in.consistentapp.tasks.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> getAll(String ownerId) {
        return repo.findByOwnerId(ownerId);
    }

    public List<Task> getByStatus(String ownerId, String status) {
        return repo.findByOwnerIdAndStatus(ownerId, status);
    }

    public List<Task> getByPriority(String ownerId, String priority) {
        return repo.findByOwnerIdAndPriority(ownerId, priority);
    }

    public Optional<Task> getById(String id, String ownerId) {
        return repo.findByIdAndOwnerId(id, ownerId);
    }

    public Task create(Task task, String ownerId) {
        task.setOwnerId(ownerId);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return repo.save(task);
    }

    public Optional<Task> update(String id, String ownerId, Map<String, Object> fields) {
        return repo.findByIdAndOwnerId(id, ownerId).map(task -> {
            if (fields.containsKey("title"))       task.setTitle((String) fields.get("title"));
            if (fields.containsKey("description")) task.setDescription((String) fields.get("description"));
            if (fields.containsKey("status"))      task.setStatus((String) fields.get("status"));
            if (fields.containsKey("priority"))    task.setPriority((String) fields.get("priority"));
            if (fields.containsKey("assignee"))    task.setAssignee((String) fields.get("assignee"));
            if (fields.containsKey("dueDate"))     task.setDueDate((String) fields.get("dueDate"));
            task.setUpdatedAt(Instant.now());
            return repo.save(task);
        });
    }

    public boolean delete(String id, String ownerId) {
        return repo.findByIdAndOwnerId(id, ownerId).map(task -> {
            repo.delete(task);
            return true;
        }).orElse(false);
    }

    public Map<String, Long> stats(String ownerId) {
        return Map.of(
            "total",       repo.countByOwnerIdAndStatus(ownerId, "TODO")
                         + repo.countByOwnerIdAndStatus(ownerId, "IN_PROGRESS")
                         + repo.countByOwnerIdAndStatus(ownerId, "DONE")
                         + repo.countByOwnerIdAndStatus(ownerId, "CANCELLED"),
            "todo",        repo.countByOwnerIdAndStatus(ownerId, "TODO"),
            "in_progress", repo.countByOwnerIdAndStatus(ownerId, "IN_PROGRESS"),
            "done",        repo.countByOwnerIdAndStatus(ownerId, "DONE"),
            "cancelled",   repo.countByOwnerIdAndStatus(ownerId, "CANCELLED")
        );
    }
}
