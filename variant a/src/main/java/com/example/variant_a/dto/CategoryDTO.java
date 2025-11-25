package com.example.variant_a.dto;

import java.time.LocalDateTime;

import com.example.variant_a.entity.Category;

public class CategoryDTO {
    private Long id;
    private String code;
    private String name;
    private LocalDateTime updatedAt;

    public CategoryDTO() {}

    public CategoryDTO(Category category) {
        this.id = category.getId();
        this.code = category.getCode();
        this.name = category.getName();
        this.updatedAt = category.getUpdatedAt();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
