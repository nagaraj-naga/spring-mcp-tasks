package in.consistentapp.tasks.repository;

import in.consistentapp.tasks.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByOwnerId(String ownerId);
    List<Task> findByOwnerIdAndStatus(String ownerId, String status);
    List<Task> findByOwnerIdAndPriority(String ownerId, String priority);
    Optional<Task> findByIdAndOwnerId(String id, String ownerId);
    void deleteByIdAndOwnerId(String id, String ownerId);
    long countByOwnerIdAndStatus(String ownerId, String status);
}
