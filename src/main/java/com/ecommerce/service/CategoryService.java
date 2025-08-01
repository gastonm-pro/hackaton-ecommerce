package com.ecommerce.service;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.mapper.CategoryMapper;
import com.ecommerce.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }
    
    public List<CategoryDTO> findAllCategories() {
        return categoryRepository.findAll().stream()
            .map(categoryMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> findActiveCategories() {
        return categoryRepository.findByActiveTrue().stream()
            .map(categoryMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public List<CategoryDTO> findActiveCategoriesOrderByName() {
        return categoryRepository.findAllActiveOrderByName().stream()
            .map(categoryMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public Optional<CategoryDTO> findById(Long id) {
        return categoryRepository.findById(id)
            .map(categoryMapper::toDTO);
    }
    
    public Optional<CategoryDTO> findByName(String name) {
        return categoryRepository.findByName(name)
            .map(categoryMapper::toDTO);
    }
    
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        if (categoryRepository.existsByName(categoryDTO.getName())) {
            throw new RuntimeException("Category with name '" + categoryDTO.getName() + "' already exists");
        }
        
        Category category = categoryMapper.toEntity(categoryDTO);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDTO(savedCategory);
    }
    
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category existingCategory = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check if the name is being changed and if the new name already exists
        if (!existingCategory.getName().equals(categoryDTO.getName()) && 
            categoryRepository.existsByName(categoryDTO.getName())) {
            throw new RuntimeException("Category with name '" + categoryDTO.getName() + "' already exists");
        }
        
        categoryMapper.updateEntity(existingCategory, categoryDTO);
        Category updatedCategory = categoryRepository.save(existingCategory);
        return categoryMapper.toDTO(updatedCategory);
    }
    
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check if category has products
        if (!category.getProducts().isEmpty()) {
            throw new RuntimeException("Cannot delete category with associated products. Move or delete products first.");
        }
        
        categoryRepository.deleteById(id);
    }
    
    public CategoryDTO toggleCategoryStatus(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        category.setActive(!category.getActive());
        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toDTO(updatedCategory);
    }
    
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
    
    public List<CategoryDTO> getCategoriesWithProductCount() {
        List<Object[]> results = categoryRepository.findActiveCategoriesWithProductCount();
        return results.stream()
            .map(result -> {
                Category category = (Category) result[0];
                Long productCount = (Long) result[1];
                CategoryDTO dto = categoryMapper.toDTO(category);
                dto.setProductCount(productCount.intValue());
                return dto;
            })
            .collect(Collectors.toList());
    }
}