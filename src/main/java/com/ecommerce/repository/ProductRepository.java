package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Productos activos
    Page<Product> findByActiveTrue(Pageable pageable);
    
    // Productos por categoría
    Page<Product> findByCategoryIdAndActiveTrue(Long categoryId, Pageable pageable);
    
    // Productos destacados
    Page<Product> findByFeaturedTrueAndActiveTrue(Pageable pageable);
    
    // Búsqueda por nombre
    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Product> searchByNameOrDescription(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Productos por rango de precio
    Page<Product> findByActiveTrueAndPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    // Productos con descuento
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.discountPrice IS NOT NULL")
    Page<Product> findDiscountedProducts(Pageable pageable);
    
    // Verificar existencia por SKU
    boolean existsBySku(String sku);
    
    Optional<Product> findBySku(String sku);
    
    // Productos populares (basado en cantidad de órdenes)
    @Query("SELECT p FROM Product p JOIN p.orderItems oi GROUP BY p ORDER BY COUNT(oi) DESC")
    List<Product> findPopularProducts(Pageable pageable);
    
    // Productos relacionados por categoría
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.id != :productId AND p.active = true")
    List<Product> findRelatedProducts(@Param("categoryId") Long categoryId, @Param("productId") Long productId, Pageable pageable);
    
    // Búsqueda avanzada
    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:searchTerm IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Product> findWithFilters(@Param("categoryId") Long categoryId,
                                  @Param("minPrice") BigDecimal minPrice,
                                  @Param("maxPrice") BigDecimal maxPrice,
                                  @Param("searchTerm") String searchTerm,
                                  Pageable pageable);
}