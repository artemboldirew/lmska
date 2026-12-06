package github.artemboldirew.lmska.core.dto.request;

import java.util.UUID;

public record TaskAttemptRequestDTO(UUID userId, UUID taskId) {
    public TaskAttemptRequestDTO {
        if (userId == null || taskId == null) throw new IllegalArgumentException("User and task ids are required");
    }
}
