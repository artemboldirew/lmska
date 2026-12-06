package github.artemboldirew.lmska.core.controller;

import com.github.artemboldirew.lmska.bring.annotation.Component;
import com.github.artemboldirew.lmska.bring.web.annotation.Body;
import com.github.artemboldirew.lmska.bring.web.annotation.DELETE;
import com.github.artemboldirew.lmska.bring.web.annotation.GET;
import com.github.artemboldirew.lmska.bring.web.annotation.POST;
import com.github.artemboldirew.lmska.bring.web.annotation.PUT;
import com.github.artemboldirew.lmska.bring.web.annotation.Param;
import github.artemboldirew.lmska.core.dto.request.CategoryRequestDTO;
import github.artemboldirew.lmska.core.dto.response.CategoryDTO;
import github.artemboldirew.lmska.core.service.CategoryService;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public final class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GET("/categories")
    public List<CategoryDTO> findAll() {
        return service.findAll().stream().map(CategoryDTO::from).toList();
    }

    @GET("/categories/by-id")
    public CategoryDTO find(@Param("id") UUID id) {
        return CategoryDTO.from(Objects.requireNonNull(service.find(id), "Unknown category: " + id));
    }

    @POST("/categories")
    public CategoryDTO create(@Body CategoryRequestDTO body) {
        return CategoryDTO.from(service.create(body.name(), body.description()));
    }

    @PUT("/categories")
    public CategoryDTO update(@Param("id") UUID id, @Body CategoryRequestDTO body) {
        return CategoryDTO.from(service.update(id, body.name(), body.description()));
    }

    @DELETE("/categories")
    public void delete(@Param("id") UUID id) {
        service.delete(id);
    }
}
