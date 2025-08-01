package com.ecommerce.mapper;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    
    private final CategoryMapper categoryMapper;
    
    public ProductMapper(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setDiscountPrice(product.getDiscountPrice());
        dto.setDiscountPercentage(product.getDiscountPercentage());
        dto.setStock(product.getStock());
        dto.setSku(product.getSku());
        dto.setImageUrls(product.getImageUrls());
        dto.setFeatured(product.getFeatured());
        dto.setActive(product.getActive());
        dto.setBrand(product.getBrand());
        dto.setWeight(product.getWeight());
        dto.setDimensions(product.getDimensions());
        dto.setAiGeneratedName(product.getAiGeneratedName());
        dto.setAiGeneratedDescription(product.getAiGeneratedDescription());
        dto.setAiGeneratedPrice(product.getAiGeneratedPrice());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        if (product.getCategory() != null) {
            dto.setCategory(categoryMapper.toDTO(product.getCategory()));
        }
        
        return dto;
    }
    
    public Product toEntity(ProductDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setDiscountPrice(dto.getDiscountPrice());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setStock(dto.getStock());
        product.setSku(dto.getSku());
        product.setImageUrls(dto.getImageUrls());
        product.setFeatured(dto.getFeatured());
        product.setActive(dto.getActive());
        product.setBrand(dto.getBrand());
        product.setWeight(dto.getWeight());
        product.setDimensions(dto.getDimensions());
        product.setAiGeneratedName(dto.getAiGeneratedName());
        product.setAiGeneratedDescription(dto.getAiGeneratedDescription());
        product.setAiGeneratedPrice(dto.getAiGeneratedPrice());
        
        if (dto.getCategory() != null) {
            product.setCategory(categoryMapper.toEntity(dto.getCategory()));
        }
        
        return product;
    }
    
    public void updateEntity(Product product, ProductDTO dto) {
        if (product == null || dto == null) {
            return;
        }
        
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setDiscountPrice(dto.getDiscountPrice());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setStock(dto.getStock());
        product.setSku(dto.getSku());
        product.setImageUrls(dto.getImageUrls());
        product.setFeatured(dto.getFeatured());
        product.setActive(dto.getActive());
        product.setBrand(dto.getBrand());
        product.setWeight(dto.getWeight());
        product.setDimensions(dto.getDimensions());
        product.setAiGeneratedName(dto.getAiGeneratedName());
        product.setAiGeneratedDescription(dto.getAiGeneratedDescription());
        product.setAiGeneratedPrice(dto.getAiGeneratedPrice());
    }
}