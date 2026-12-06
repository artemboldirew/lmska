package github.artemboldirew.lmska.core.controller;

import com.github.artemboldirew.lmska.bring.annotation.Component;
import com.github.artemboldirew.lmska.bring.web.annotation.Body;
import com.github.artemboldirew.lmska.bring.web.annotation.DELETE;
import com.github.artemboldirew.lmska.bring.web.annotation.GET;
import com.github.artemboldirew.lmska.bring.web.annotation.POST;
import com.github.artemboldirew.lmska.bring.web.annotation.PUT;
import com.github.artemboldirew.lmska.bring.web.annotation.Param;
import github.artemboldirew.lmska.core.dto.request.UserRequestDTO;
import github.artemboldirew.lmska.core.dto.response.UserDTO;
import github.artemboldirew.lmska.core.service.UserService;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public final class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GET("/users")
    public List<UserDTO> findAll() {
        return service.findAll().stream().map(UserDTO::from).toList();
    }

    @GET("/users/by-id")
    public UserDTO find(@Param("id") UUID id) {
        return UserDTO.from(Objects.requireNonNull(service.find(id), "Unknown user: " + id));
    }

    @POST("/users")
    public UserDTO create(@Body UserRequestDTO body) {
        return UserDTO.from(service.create(body.username(), body.email()));
    }

    @PUT("/users")
    public UserDTO update(@Param("id") UUID id, @Body UserRequestDTO body) {
        return UserDTO.from(service.update(id, body.username(), body.email()));
    }

    @DELETE("/users")
    public void delete(@Param("id") UUID id) {
        service.delete(id);
    }
}
