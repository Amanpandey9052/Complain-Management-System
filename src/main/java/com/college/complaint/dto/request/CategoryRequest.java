package com.college.complaint.dto.request;

import com.college.complaint.enums.SolverType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    @NotNull(message = "Default solver type is required")
    private SolverType defaultSolverType;

    @Min(value = 1, message = "Estimated hours must be at least 1")
    private int estimatedHours = 4;

    private String description;

    private Boolean active = true;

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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
