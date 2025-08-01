package com.ecommerce.repository;

import com.ecommerce.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    Optional<Category> findByName(String name);
    
    List<Category> findByActiveTrue();
    
    boolean existsByName(String name);
    
    @Query("SELECT c FROM Category c WHERE c.active = true ORDER BY c.name")
    List<Category> findAllActiveOrderByName();
    
    @Query("SELECT c, COUNT(p) FROM Category c LEFT JOIN c.products p WHERE c.active = true GROUP BY c ORDER BY c.name")
    List<Object[]> findActiveCategoriesWithProductCount();
}