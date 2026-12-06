package github.artemboldirew.lmska.core.dto.response;

import github.artemboldirew.lmska.core.entity.Task;
import github.artemboldirew.lmska.core.entity.TaskAttempt;

import java.util.List;
import java.util.UUID;

public record TaskDTO(UUID id, UUID categoryId, String title, String description, List<UUID> attemptIds) {
    public static TaskDTO from(Task task) {
        return new TaskDTO(task.getId(), task.getCategory().getId(), task.getTitle(), task.getDescription(),
                task.getAttempts().stream().map(TaskAttempt::getId).toList());
    }
}
