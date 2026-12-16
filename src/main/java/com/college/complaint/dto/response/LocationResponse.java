package com.college.complaint.dto.response;

import com.college.complaint.entity.Location;

public class LocationResponse {

    private Long id;
    private String name;
    private String locationType;
    private int totalFloors;
    private boolean hasRooms;
    private String description;
    private boolean active;

    public static LocationResponse fromEntity(Location location) {
        LocationResponse dto = new LocationResponse();
        dto.setId(location.getId());
        dto.setName(location.getName());
        dto.setLocationType(location.getLocationType());
        dto.setTotalFloors(location.getTotalFloors());
        dto.setHasRooms(location.isHasRooms());
        dto.setDescription(location.getDescription());
        dto.setActive(location.isActive());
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
