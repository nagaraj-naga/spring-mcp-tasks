package in.consistentapp.tasks.mcp;

import in.consistentapp.tasks.config.UserContextConfig;
import in.consistentapp.tasks.model.Task;
import in.consistentapp.tasks.service.TaskService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class TaskMcpTools {

    private final TaskService taskService;

    public TaskMcpTools(TaskService taskService) {
        this.taskService = taskService;
    }

    @Tool(description = "List all tasks for the current user. Optionally filter by status (TODO, IN_PROGRESS, DONE, CANCELLED) or priority (LOW, MEDIUM, HIGH, CRITICAL).")
    public List<Task> listTasks(
            @ToolParam(description = "Filter by status: TODO, IN_PROGRESS, DONE, CANCELLED. Leave empty for all.", required = false) String status,
            @ToolParam(description = "Filter by priority: LOW, MEDIUM, HIGH, CRITICAL. Leave empty for all.", required = false) String priority) {
        String userId = UserContextConfig.currentUserId();
        if (status != null && !status.isBlank())   return taskService.getByStatus(userId, status.toUpperCase());
        if (priority != null && !priority.isBlank()) return taskService.getByPriority(userId, priority.toUpperCase());
        return taskService.getAll(userId);
    }

    @Tool(description = "Get a specific task by its ID. Returns the task or an error message.")
    public Task getTask(@ToolParam(description = "The task ID") String id) {
        String userId = UserContextConfig.currentUserId();
        return taskService.getById(id, userId).orElse(null);
    }

    @Tool(description = "Create a new task. Title is required. Status defaults to TODO, priority defaults to MEDIUM.")
    public Task createTask(
            @ToolParam(description = "Task title (required)") String title,
            @ToolParam(description = "Task description", required = false) String description,
            @ToolParam(description = "Priority: LOW, MEDIUM, HIGH, CRITICAL", required = false) String priority,
            @ToolParam(description = "Assignee name or email", required = false) String assignee,
            @ToolParam(description = "Due date in YYYY-MM-DD format", required = false) String dueDate) {
        String userId = UserContextConfig.currentUserId();
        Task task = new Task();
        task.setTitle(title);
        if (description != null) task.setDescription(description);
        if (priority != null && !priority.isBlank()) task.setPriority(priority.toUpperCase());
        if (assignee != null) task.setAssignee(assignee);
        if (dueDate != null) task.setDueDate(dueDate);
        return taskService.create(task, userId);
    }

    @Tool(description = "Update an existing task fields. Only provided non-null fields will be updated.")
    public Task updateTask(
            @ToolParam(description = "Task ID to update") String id,
            @ToolParam(description = "New title", required = false) String title,
            @ToolParam(description = "New description", required = false) String description,
            @ToolParam(description = "New status: TODO, IN_PROGRESS, DONE, CANCELLED", required = false) String status,
            @ToolParam(description = "New priority: LOW, MEDIUM, HIGH, CRITICAL", required = false) String priority,
            @ToolParam(description = "New assignee", required = false) String assignee,
            @ToolParam(description = "New due date YYYY-MM-DD", required = false) String dueDate) {
        String userId = UserContextConfig.currentUserId();
        Map<String, Object> fields = new HashMap<>();
        if (title != null)       fields.put("title", title);
        if (description != null) fields.put("description", description);
        if (status != null)      fields.put("status", status.toUpperCase());
        if (priority != null)    fields.put("priority", priority.toUpperCase());
        if (assignee != null)    fields.put("assignee", assignee);
        if (dueDate != null)     fields.put("dueDate", dueDate);
        return taskService.update(id, userId, fields).orElse(null);
    }

    @Tool(description = "Delete a task by ID. Returns success status and message.")
    public Map<String, String> deleteTask(@ToolParam(description = "Task ID to delete") String id) {
        String userId = UserContextConfig.currentUserId();
        boolean deleted = taskService.delete(id, userId);
        Map<String, String> result = new HashMap<>();
        result.put("status", deleted ? "deleted" : "not_found");
        result.put("id", id);
        return result;
    }

    @Tool(description = "Get task statistics: total count and counts by status (todo, in_progress, done, cancelled).")
    public Map<String, Long> taskStats() {
        return taskService.stats(UserContextConfig.currentUserId());
    }

    @Tool(description = "Mark a task as DONE (completed).")
    public Task completeTask(@ToolParam(description = "Task ID to mark as done") String id) {
        String userId = UserContextConfig.currentUserId();
        return taskService.update(id, userId, Map.of("status", "DONE")).orElse(null);
    }

    @Tool(description = "Mark a task as IN_PROGRESS (start working on it).")
    public Task startTask(@ToolParam(description = "Task ID to start") String id) {
        String userId = UserContextConfig.currentUserId();
        return taskService.update(id, userId, Map.of("status", "IN_PROGRESS")).orElse(null);
    }
}
