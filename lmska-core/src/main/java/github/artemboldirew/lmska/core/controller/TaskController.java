package github.artemboldirew.lmska.core.controller;

import com.github.artemboldirew.lmska.bring.annotation.Component;
import com.github.artemboldirew.lmska.bring.web.annotation.Body;
import com.github.artemboldirew.lmska.bring.web.annotation.DELETE;
import com.github.artemboldirew.lmska.bring.web.annotation.GET;
import com.github.artemboldirew.lmska.bring.web.annotation.POST;
import com.github.artemboldirew.lmska.bring.web.annotation.PUT;
import com.github.artemboldirew.lmska.bring.web.annotation.Param;
import github.artemboldirew.lmska.core.dto.request.TaskRequestDTO;
import github.artemboldirew.lmska.core.dto.response.TaskDTO;
import github.artemboldirew.lmska.core.service.TaskService;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public final class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GET("/tasks")
    public List<TaskDTO> findAll() {
        return service.findAll().stream().map(TaskDTO::from).toList();
    }

    @GET("/tasks/by-id")
    public TaskDTO find(@Param("id") UUID id) {
        return TaskDTO.from(Objects.requireNonNull(service.find(id), "Unknown task: " + id));
    }

    @GET("/tasks/by-category")
    public List<TaskDTO> findByCategory(@Param("categoryId") UUID categoryId) {
        return service.findByCategory(categoryId).stream().map(TaskDTO::from).toList();
    }

    @POST("/tasks")
    public TaskDTO create(@Body TaskRequestDTO body) {
        return TaskDTO.from(service.create(body.categoryId(), body.title(), body.description()));
    }

    @PUT("/tasks")
    public TaskDTO update(@Param("id") UUID id, @Body TaskRequestDTO body) {
        return TaskDTO.from(service.update(id, body.categoryId(), body.title(), body.description()));
    }

    @DELETE("/tasks")
    public void delete(@Param("id") UUID id) {
        service.delete(id);
    }
}
