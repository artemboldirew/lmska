package github.artemboldirew.lmska.core.service;

import com.github.artemboldirew.lmska.bibernate.EntityManager;
import com.github.artemboldirew.lmska.bring.annotation.Component;
import github.artemboldirew.lmska.core.config.ConfiguredEntityManager;
import github.artemboldirew.lmska.core.entity.*;
import java.util.List;
import java.util.UUID;

@Component
public class TaskAttemptServiceImp implements TaskAttemptService {
    private final ConfiguredEntityManager entityManager;
    public TaskAttemptServiceImp(ConfiguredEntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public TaskAttempt create(UUID userId, UUID taskId) {
        return entityManager.inOperation(em -> {
            User user = em.find(User.class, userId);
            Task task = em.find(Task.class, taskId);
            if (user == null) throw new IllegalArgumentException("Unknown user: " + userId);
            if (task == null) throw new IllegalArgumentException("Unknown task: " + taskId);
            TaskAttempt attempt = new TaskAttempt(UUID.randomUUID(), user, task);
            em.persist(attempt);
            em.flush();
            return attempt;
        });
    }

    public TaskAttempt find(UUID id) {
        return entityManager.inOperation(em -> em.find(TaskAttempt.class, id));
    }

    public List<TaskAttempt> findAll() {
        return entityManager.inOperation(em -> em.query("SELECT id FROM task_attempts").stream()
                .map(row -> em.find(TaskAttempt.class, row.get("id"))).toList());
    }

    public List<TaskAttempt> findByUser(UUID userId) {
        return entityManager.inOperation(em -> em.query("SELECT id FROM task_attempts WHERE user_id = ?", userId)
                .stream().map(row -> em.find(TaskAttempt.class, row.get("id"))).toList());
    }

    public List<TaskAttempt> findByTask(UUID taskId) {
        return entityManager.inOperation(em -> em.query("SELECT id FROM task_attempts WHERE task_id = ?", taskId)
                .stream().map(row -> em.find(TaskAttempt.class, row.get("id"))).toList());
    }

    public TaskAttempt updateAnswer(UUID id, String answer) {
        return entityManager.inOperation(em -> {
            TaskAttempt attempt = require(em, id);
            setAnswer(attempt, answer);
            em.flush();
            return attempt;
        });
    }

    public TaskAttempt submit(UUID id, String answer) {
        if (answer == null || answer.isBlank()) throw new IllegalArgumentException("Ответ не должен быть пустым");
        return entityManager.inOperation(em -> {
            TaskAttempt attempt = require(em, id);
            setAnswer(attempt, answer);
            attempt.setStatus(AttemptStatus.SUBMITTED);
            em.flush();
            return attempt;
        });
    }

    public TaskAttempt grade(UUID id, double score, boolean correct) {
        return entityManager.inOperation(em -> {
            TaskAttempt attempt = require(em, id);
            if (attempt.getStatus() != AttemptStatus.SUBMITTED) throw new IllegalStateException("Attempt is not submitted: " + id);
            if (!Double.isFinite(score) || score < 0) throw new IllegalArgumentException("Invalid score: " + score);
            attempt.setScore(score);
            attempt.setStatus(correct ? AttemptStatus.CORRECT : AttemptStatus.INCORRECT);
            attempt.setCompletedAt(System.currentTimeMillis());
            em.flush();
            return attempt;
        });
    }

    public void delete(UUID id) {
        entityManager.inOperation(em -> {
            em.remove(require(em, id));
            em.flush();
            return null;
        });
    }

    private static void setAnswer(TaskAttempt attempt, String answer) {
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS)
            throw new IllegalStateException("Attempt already submitted: " + attempt.getId());
        if (answer != null && answer.length() > 255) throw new IllegalArgumentException("Answer exceeds 255 characters");
        attempt.setAnswer(answer);
    }

    private TaskAttempt require(EntityManager em, UUID id) {
        TaskAttempt attempt = em.find(TaskAttempt.class, id);
        if (attempt == null) throw new IllegalArgumentException("Unknown attempt: " + id);
        return attempt;
    }
}
