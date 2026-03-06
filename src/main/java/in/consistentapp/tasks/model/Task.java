package in.consistentapp.tasks.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

@Document(collection = "tasks")
public class Task {

    @Id
    private String id;

    @NotBlank
    private String title;

    private String description;

    private String status;      // TODO, IN_PROGRESS, DONE, CANCELLED

    private String priority;    // LOW, MEDIUM, HIGH, CRITICAL

    private String assignee;

    private String dueDate;

    @Indexed
    private String ownerId;     // OAuth2 subject (user)

    private Instant createdAt;
    private Instant updatedAt;

    public Task() {
        this.status    = "TODO";
        this.priority  = "MEDIUM";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    // Getters & Setters
    public String getId()                        { return id; }
    public void   setId(String id)               { this.id = id; }
    public String getTitle()                     { return title; }
    public void   setTitle(String title)         { this.title = title; }
    public String getDescription()               { return description; }
    public void   setDescription(String d)       { this.description = d; }
    public String getStatus()                    { return status; }
    public void   setStatus(String status)       { this.status = status; }
    public String getPriority()                  { return priority; }
    public void   setPriority(String priority)   { this.priority = priority; }
    public String getAssignee()                  { return assignee; }
    public void   setAssignee(String assignee)   { this.assignee = assignee; }
    public String getDueDate()                   { return dueDate; }
    public void   setDueDate(String dueDate)     { this.dueDate = dueDate; }
    public String getOwnerId()                   { return ownerId; }
    public void   setOwnerId(String ownerId)     { this.ownerId = ownerId; }
    public Instant getCreatedAt()                { return createdAt; }
    public void    setCreatedAt(Instant t)       { this.createdAt = t; }
    public Instant getUpdatedAt()                { return updatedAt; }
    public void    setUpdatedAt(Instant t)       { this.updatedAt = t; }
}
