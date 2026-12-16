package com.college.complaint.repository;

import com.college.complaint.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Location> findByActiveTrueOrderByLocationTypeAscNameAsc();

    List<Location> findAllByOrderByLocationTypeAscNameAsc();

    Optional<Location> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
