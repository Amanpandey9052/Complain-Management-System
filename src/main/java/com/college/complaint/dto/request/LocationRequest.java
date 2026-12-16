package com.college.complaint.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class LocationRequest {

    @NotBlank(message = "Location name is required")
    private String name;

    @NotBlank(message = "Location type is required (BLOCK, HOSTEL, OPEN_AREA)")
    private String locationType;

    @Min(value = 0, message = "Total floors cannot be negative")
    private int totalFloors;

    private boolean hasRooms = true;

    private String description;

    private Boolean active = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public void setTotalFloors(int totalFloors) {
        this.totalFloors = totalFloors;
    }

    public boolean isHasRooms() {
        return hasRooms;
    }

    public void setHasRooms(boolean hasRooms) {
        this.hasRooms = hasRooms;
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
