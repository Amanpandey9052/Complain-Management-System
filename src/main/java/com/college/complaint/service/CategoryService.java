package com.college.complaint.service;

import com.college.complaint.dto.request.CategoryRequest;
import com.college.complaint.dto.response.CategoryResponse;
import com.college.complaint.entity.ComplaintCategory;
import com.college.complaint.exception.DuplicateResourceException;
import com.college.complaint.exception.ResourceNotFoundException;
import com.college.complaint.repository.ComplaintCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final ComplaintCategoryRepository categoryRepository;

    public CategoryService(ComplaintCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(CategoryResponse::fromEntity)
                .toList();
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(CategoryResponse::fromEntity)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        ComplaintCategory category = new ComplaintCategory();
        category.setName(name);
        category.setDefaultSolverType(request.getDefaultSolverType());
        category.setEstimatedHours(request.getEstimatedHours());
        category.setDescription(request.getDescription());
        category.setActive(request.getActive() == null || request.getActive());
        return CategoryResponse.fromEntity(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        ComplaintCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        category.setName(request.getName().trim());
        category.setDefaultSolverType(request.getDefaultSolverType());
        category.setEstimatedHours(request.getEstimatedHours());
        category.setDescription(request.getDescription());
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }
        return CategoryResponse.fromEntity(categoryRepository.save(category));
    }
}
