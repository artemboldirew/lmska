package github.artemboldirew.lmska.core.dto.request;

import java.util.UUID;

public record TaskRequestDTO(UUID categoryId, String title, String description) {
    public TaskRequestDTO {
        if (categoryId == null) throw new IllegalArgumentException("Category id is required");
    }
}
