package com.college.complaint.service;

import com.college.complaint.dto.request.LocationRequest;
import com.college.complaint.dto.response.LocationResponse;
import com.college.complaint.entity.Location;
import com.college.complaint.exception.DuplicateResourceException;
import com.college.complaint.exception.ResourceNotFoundException;
import com.college.complaint.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public List<LocationResponse> getActiveLocations() {
        return locationRepository.findByActiveTrueOrderByLocationTypeAscNameAsc().stream()
                .map(LocationResponse::fromEntity)
                .toList();
    }

    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAllByOrderByLocationTypeAscNameAsc().stream()
                .map(LocationResponse::fromEntity)
                .toList();
    }

    @Transactional
    public LocationResponse createLocation(LocationRequest request) {
        String name = request.getName().trim();
        if (locationRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Location already exists: " + name);
        }
        Location location = new Location();
        location.setName(name);
        location.setLocationType(request.getLocationType().trim().toUpperCase());
        location.setTotalFloors(request.getTotalFloors());
        location.setHasRooms(request.isHasRooms());
        location.setDescription(request.getDescription());
        location.setActive(request.getActive() == null || request.getActive());
        return LocationResponse.fromEntity(locationRepository.save(location));
    }

    @Transactional
    public LocationResponse updateLocation(Long id, LocationRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with id: " + id));
        location.setName(request.getName().trim());
        location.setLocationType(request.getLocationType().trim().toUpperCase());
        location.setTotalFloors(request.getTotalFloors());
        location.setHasRooms(request.isHasRooms());
        location.setDescription(request.getDescription());
        if (request.getActive() != null) {
            location.setActive(request.getActive());
        }
        return LocationResponse.fromEntity(locationRepository.save(location));
    }
}
