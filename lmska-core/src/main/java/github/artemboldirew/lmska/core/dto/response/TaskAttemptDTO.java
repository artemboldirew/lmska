package github.artemboldirew.lmska.core.dto.response;

import github.artemboldirew.lmska.core.entity.TaskAttempt;

import java.util.UUID;

public record TaskAttemptDTO(UUID id, UUID userId, UUID taskId, String answer, String status,
        Double score, Long startedAt, Long completedAt) {
    public static TaskAttemptDTO from(TaskAttempt taskAttempt) {
        return new TaskAttemptDTO(taskAttempt.getId(), taskAttempt.getUser().getId(), taskAttempt.getTask().getId(),
                taskAttempt.getAnswer(), taskAttempt.getStatus().name(), taskAttempt.getScore(),
                taskAttempt.getStartedAt(), taskAttempt.getCompletedAt());
    }
}
