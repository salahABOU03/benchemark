package com.example.variant_a.resource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.example.variant_a.dto.ItemDTO;
import com.example.variant_a.entity.Category;
import com.example.variant_a.entity.Item;
import com.example.variant_a.repository.CategoryRepository;
import com.example.variant_a.repository.ItemRepository;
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

@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionManager transactionManager;

    public ItemResource() {
        ServiceLocator locator = ServiceLocator.getInstance();
        this.itemRepository = locator.getItemRepository();
        this.categoryRepository = locator.getCategoryRepository();
        this.transactionManager = locator.getTransactionManager();
    }

    @GET
    public Response getItems(@QueryParam("categoryId") Long categoryId,
                             @QueryParam("page") @DefaultValue("0") int page,
                             @QueryParam("size") @DefaultValue("50") int size) {
        List<ItemDTO> items = transactionManager.executeWithoutTransaction(em -> {
            List<Item> itemList;
            if (categoryId != null) {
                itemList = itemRepository.findByCategoryId(categoryId, page, size);
            } else {
                itemList = itemRepository.findAll(page, size);
            }
            return itemList.stream()
                    .map(ItemDTO::new)
                    .collect(Collectors.toList());
        });
        
        long total = transactionManager.executeWithoutTransaction(em -> {
            if (categoryId != null) {
                return itemRepository.countByCategoryId(categoryId);
            } else {
                return itemRepository.count();
            }
        });
        
        return Response.ok(items)
                .header("X-Total-Count", total)
                .build();
    }

    @GET
    @Path("/{id}")
    public Response getItem(@PathParam("id") Long id) {
        ItemDTO itemDTO = transactionManager.executeWithoutTransaction(em -> {
            Item item = itemRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Item not found", Response.Status.NOT_FOUND));
            return new ItemDTO(item);
        });
        return Response.ok(itemDTO).build();
    }

    @POST
    public Response createItem(@Valid Item item) {
        ItemDTO savedDTO = transactionManager.executeInTransaction(em -> {
            if (item.getCategory() != null && item.getCategory().getId() != null) {
                Category category = categoryRepository.findById(item.getCategory().getId())
                        .orElseThrow(() -> new WebApplicationException("Category not found", Response.Status.NOT_FOUND));
                item.setCategory(category);
            }
            item.setUpdatedAt(LocalDateTime.now());
            Item saved = itemRepository.save(item);
            return new ItemDTO(saved);
        });
        return Response.status(Response.Status.CREATED).entity(savedDTO).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateItem(@PathParam("id") Long id, @Valid Item item) {
        ItemDTO updatedDTO = transactionManager.executeInTransaction(em -> {
            Item existing = itemRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Item not found", Response.Status.NOT_FOUND));
            
            if (item.getCategory() != null && item.getCategory().getId() != null) {
                Category category = categoryRepository.findById(item.getCategory().getId())
                        .orElseThrow(() -> new WebApplicationException("Category not found", Response.Status.NOT_FOUND));
                item.setCategory(category);
            }
            
            item.setId(id);
            item.setUpdatedAt(LocalDateTime.now());
            Item updated = itemRepository.save(item);
            return new ItemDTO(updated);
        });
        return Response.ok(updatedDTO).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteItem(@PathParam("id") Long id) {
        transactionManager.executeInTransaction(em -> {
            Item item = itemRepository.findById(id)
                    .orElseThrow(() -> new WebApplicationException("Item not found", Response.Status.NOT_FOUND));
            itemRepository.delete(item);
        });
        return Response.noContent().build();
    }
}
