package ch.zli.m223.controller;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.CategoryDto;
import ch.zli.m223.dto.CategoryMapper;
import ch.zli.m223.model.Category;
import ch.zli.m223.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PathParam;

@Path("/categories")
@Tag(name = "Categories", description = "Handling of categories")
public class CategoryController {

    @Inject
    CategoryService categoryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Categories.", description = "Returns a list of all categories.")
    public List<Category> index() {
        return categoryService.findAll();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Creates a new category.", description = "Creates a new category and returns the newly added category.")
    public CategoryDto create(@NotNull @Valid CategoryDto dto) {
       Category category = categoryService.createCategory(CategoryMapper.toEntity(dto));
       return CategoryMapper.toDto(category);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a category.", description = "Delete a category and returns nothing")
    public void deleteCategory(@PathParam("id") Long id) {
      categoryService.deleteCategory(id);
    }

    @PATCH
    @Path("/{id}")
    @Operation(summary = "Updates a category.", description = "Updates the title of a category and returns the updated category.")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Category updateCategory(@PathParam("id") Long id, @NotNull @Valid CategoryDto dto) {
      return categoryService.updateCategory(id, CategoryMapper.toEntity(dto));
    }
}
