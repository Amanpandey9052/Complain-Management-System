package com.college.complaint.dto.response;

import com.college.complaint.entity.ComplaintCategory;
import com.college.complaint.enums.SolverType;

public class CategoryResponse {

    private Long id;
    private String name;
    private SolverType defaultSolverType;
    private int estimatedHours;
    private String description;
    private boolean active;

    public static CategoryResponse fromEntity(ComplaintCategory category) {
        CategoryResponse dto = new CategoryResponse();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDefaultSolverType(category.getDefaultSolverType());
        dto.setEstimatedHours(category.getEstimatedHours());
        dto.setDescription(category.getDescription());
        dto.setActive(category.isActive());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SolverType getDefaultSolverType() {
        return defaultSolverType;
    }

    public void setDefaultSolverType(SolverType defaultSolverType) {
        this.defaultSolverType = defaultSolverType;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
