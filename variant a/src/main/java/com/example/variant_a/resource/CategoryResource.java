package com.example.variant_a.resource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.example.variant_a.dto.CategoryDTO;
import com.example.variant_a.entity.Category;
import com.example.variant_a.repository.CategoryRepository;
import com.example.variant_a.service.ServiceLocator;
import com.example.variant_a.service.TransactionManager;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryRepository categoryRepository;
    private final TransactionManager transactionManager;

    public CategoryResource() {
        ServiceLocator locator = ServiceLocator.getInstance();
        this.categoryRepository = locator.getCategoryRepository();
        this.transactionManager = locator.getTransactionManager();
    }

    @GET
    public Response getCategories(@QueryParam("page") @DefaultValue("0") int page,
                                  @QueryParam("size") @DefaultValue("50") int size) {
        List<CategoryDTO> categories = transactionManager.executeWithoutTransaction(em -> {
            List<Category> categoryList = categoryRepository.findAll(page, size);
            return categoryList.stream()
                    .map(CategoryDTO::new)
                    .collect(Collectors.toList());
        });
        long total = transactionManager.executeWithoutTransaction(em -> categoryRepository.count());
        return Response.ok(categories)
                .header("X-Total-Count", total)
                .build();
    }

    @GET
    @Path("/{id}")
    public Response getCategory(@PathParam("id") Long id) {
        CategoryDTO categoryDTO = transactionManager.executeWithoutTransaction(em -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Category not found", Response.Status.NOT_FOUND));
            return new CategoryDTO(category);
        });
        return Response.ok(categoryDTO).build();
    }

    @POST
    public Response createCategory(@Valid Category category) {
        CategoryDTO savedDTO = transactionManager.executeInTransaction(em -> {
            category.setUpdatedAt(LocalDateTime.now());
            Category saved = categoryRepository.save(category);
            return new CategoryDTO(saved);
        });
        return Response.status(Response.Status.CREATED).entity(savedDTO).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCategory(@PathParam("id") Long id, @Valid Category category) {
        CategoryDTO updatedDTO = transactionManager.executeInTransaction(em -> {
            Category existing = categoryRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Category not found", Response.Status.NOT_FOUND));
            category.setId(id);
            category.setUpdatedAt(LocalDateTime.now());
            Category updated = categoryRepository.save(category);
            return new CategoryDTO(updated);
        });
        return Response.ok(updatedDTO).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCategory(@PathParam("id") Long id) {
        transactionManager.executeInTransaction(em -> {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Category not found", Response.Status.NOT_FOUND));
            categoryRepository.delete(category);
        });
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/items")
    public Response getCategoryItems(@PathParam("id") Long id,
                                     @QueryParam("page") @DefaultValue("0") int page,
                                     @QueryParam("size") @DefaultValue("50") int size) {
        throw new WebApplicationException("Use /items?categoryId=" + id, Response.Status.BAD_REQUEST);
    }
}
