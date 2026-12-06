package github.artemboldirew.lmska.core.dto.response;

import github.artemboldirew.lmska.core.entity.TaskAttempt;
import github.artemboldirew.lmska.core.entity.User;

import java.util.List;
import java.util.UUID;

public record UserDTO(UUID id, String username, String email, List<UUID> attemptIds) {
    public static UserDTO from(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(),
                user.getAttempts().stream().map(TaskAttempt::getId).toList());
    }
}
