package com.college.complaint.repository;

import com.college.complaint.entity.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {

    List<ComplaintCategory> findByActiveTrueOrderByNameAsc();

    List<ComplaintCategory> findAllByOrderByNameAsc();

    Optional<ComplaintCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
