package github.artemboldirew.lmska.core.controller;

import com.github.artemboldirew.lmska.bring.annotation.Component;
import com.github.artemboldirew.lmska.bring.web.annotation.*;
import github.artemboldirew.lmska.core.dto.request.AnswerRequestDTO;
import github.artemboldirew.lmska.core.dto.request.GradeRequestDTO;
import github.artemboldirew.lmska.core.dto.request.TaskAttemptRequestDTO;
import github.artemboldirew.lmska.core.dto.response.TaskAttemptDTO;
import github.artemboldirew.lmska.core.service.TaskAttemptService;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public final class TaskAttemptController {
    private final TaskAttemptService service;

    public TaskAttemptController(TaskAttemptService service) {
        this.service = service;
    }

    @GET("/attempts/by-id")
    public TaskAttemptDTO find(@Param("id") UUID id) {
        return TaskAttemptDTO.from(Objects.requireNonNull(service.find(id), "Unknown attempt: " + id));
    }

    @GET("/attempts/by-user")
    public List<TaskAttemptDTO> findByUser(@Param("userId") UUID userId) {
        return service.findByUser(userId).stream().map(TaskAttemptDTO::from).toList();
    }

    @GET("/attempts/by-task")
    public List<TaskAttemptDTO> findByTask(@Param("taskId") UUID taskId) {
        return service.findByTask(taskId).stream().map(TaskAttemptDTO::from).toList();
    }

    @POST("/attempts")
    public TaskAttemptDTO create(@Body TaskAttemptRequestDTO body) {
        return TaskAttemptDTO.from(service.create(body.userId(), body.taskId()));
    }

    @PATCH("/attempts/answer")
    public TaskAttemptDTO updateAnswer(@Param("id") UUID id, @Body AnswerRequestDTO body) {
        return TaskAttemptDTO.from(service.updateAnswer(id, body.answer()));
    }

    @POST("/attempts/submit")
    public TaskAttemptDTO submit(@Param("id") UUID id, @Body AnswerRequestDTO body) {
        return TaskAttemptDTO.from(service.submit(id, body.answer()));
    }

    @POST("/attempts/grade")
    public TaskAttemptDTO grade(@Param("id") UUID id, @Body GradeRequestDTO body) {
        return TaskAttemptDTO.from(service.grade(id, body.score(), body.correct()));
    }
}
