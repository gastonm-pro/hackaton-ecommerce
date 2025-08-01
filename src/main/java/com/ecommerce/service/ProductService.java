package com.ecommerce.service;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    
    public ProductService(ProductRepository productRepository, 
                         CategoryRepository categoryRepository,
                         ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }
    
    public Page<ProductDTO> findAllProducts(int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return productRepository.findAll(pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> findActiveProducts(int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return productRepository.findByActiveTrue(pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> findFeaturedProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return productRepository.findByFeaturedTrueAndActiveTrue(pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> findProductsByCategory(Long categoryId, int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> searchProducts(String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productRepository.searchByNameOrDescription(searchTerm, pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> findProductsWithFilters(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, 
                                                   String searchTerm, int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return productRepository.findWithFilters(categoryId, minPrice, maxPrice, searchTerm, pageable)
            .map(productMapper::toDTO);
    }
    
    public Page<ProductDTO> findDiscountedProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("discountPercentage").descending());
        return productRepository.findDiscountedProducts(pageable)
            .map(productMapper::toDTO);
    }
    
    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id)
            .map(productMapper::toDTO);
    }
    
    public Optional<ProductDTO> findBySku(String sku) {
        return productRepository.findBySku(sku)
            .map(productMapper::toDTO);
    }
    
    public ProductDTO createProduct(ProductDTO productDTO) {
        if (productDTO.getSku() != null && productRepository.existsBySku(productDTO.getSku())) {
            throw new RuntimeException("Product with SKU '" + productDTO.getSku() + "' already exists");
        }
        
        Product product = productMapper.toEntity(productDTO);
        
        // Set category if provided
        if (productDTO.getCategory() != null && productDTO.getCategory().getId() != null) {
            Category category = categoryRepository.findById(productDTO.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + productDTO.getCategory().getId()));
            product.setCategory(category);
        }
        
        Product savedProduct = productRepository.save(product);
        return productMapper.toDTO(savedProduct);
    }
    
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        // Check SKU uniqueness if it's being changed
        if (productDTO.getSku() != null && 
            !productDTO.getSku().equals(existingProduct.getSku()) && 
            productRepository.existsBySku(productDTO.getSku())) {
            throw new RuntimeException("Product with SKU '" + productDTO.getSku() + "' already exists");
        }
        
        productMapper.updateEntity(existingProduct, productDTO);
        
        // Update category if provided
        if (productDTO.getCategory() != null && productDTO.getCategory().getId() != null) {
            Category category = categoryRepository.findById(productDTO.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + productDTO.getCategory().getId()));
            existingProduct.setCategory(category);
        }
        
        Product updatedProduct = productRepository.save(existingProduct);
        return productMapper.toDTO(updatedProduct);
    }
    
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
    
    public ProductDTO toggleProductStatus(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        product.setActive(!product.getActive());
        Product updatedProduct = productRepository.save(product);
        return productMapper.toDTO(updatedProduct);
    }
    
    public ProductDTO toggleFeaturedStatus(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        product.setFeatured(!product.getFeatured());
        Product updatedProduct = productRepository.save(product);
        return productMapper.toDTO(updatedProduct);
    }
    
    public ProductDTO updateStock(Long id, Integer newStock) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        product.setStock(newStock);
        Product updatedProduct = productRepository.save(product);
        return productMapper.toDTO(updatedProduct);
    }
    
    public List<ProductDTO> getPopularProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return productRepository.findPopularProducts(pageable).stream()
            .map(productMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public List<ProductDTO> getRelatedProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        if (product.getCategory() == null) {
            return List.of();
        }
        
        Pageable pageable = PageRequest.of(0, limit);
        return productRepository.findRelatedProducts(product.getCategory().getId(), productId, pageable).stream()
            .map(productMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }
}