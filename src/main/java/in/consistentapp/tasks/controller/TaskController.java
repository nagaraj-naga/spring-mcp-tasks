package in.consistentapp.tasks.controller;

import in.consistentapp.tasks.config.UserContextConfig;
import in.consistentapp.tasks.model.Task;
import in.consistentapp.tasks.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> listAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        String userId = UserContextConfig.currentUserId();
        if (status != null)   return taskService.getByStatus(userId, status.toUpperCase());
        if (priority != null) return taskService.getByPriority(userId, priority.toUpperCase());
        return taskService.getAll(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getById(@PathVariable String id) {
        return taskService.getById(id, UserContextConfig.currentUserId())
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody Task task) {
        return taskService.create(task, UserContextConfig.currentUserId());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable String id, @RequestBody Map<String, Object> fields) {
        return taskService.update(id, UserContextConfig.currentUserId(), fields)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id) {
        boolean deleted = taskService.delete(id, UserContextConfig.currentUserId());
        if (deleted) return ResponseEntity.ok(Map.of("deleted", true));
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        return taskService.stats(UserContextConfig.currentUserId());
    }
}
