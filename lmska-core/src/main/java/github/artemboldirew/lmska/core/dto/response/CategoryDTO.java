package github.artemboldirew.lmska.core.dto.response;

import github.artemboldirew.lmska.core.entity.Category;
import github.artemboldirew.lmska.core.entity.Task;

import java.util.List;
import java.util.UUID;

public record CategoryDTO(UUID id, String name, String description, List<UUID> taskIds) {
    public static CategoryDTO from(Category category) {
        return new CategoryDTO(category.getId(), category.getName(), category.getDescription(),
                category.getTasks().stream().map(Task::getId).toList());
    }
}
