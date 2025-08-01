package com.ecommerce.mapper;

import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.dto.CartSummaryDTO;
import com.ecommerce.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CartMapper {
    
    private final ProductMapper productMapper;
    
    public CartMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }
    
    public CartItemDTO toDTO(CartItem cartItem) {
        if (cartItem == null) {
            return null;
        }
        
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setQuantity(cartItem.getQuantity());
        dto.setUnitPrice(cartItem.getUnitPrice());
        dto.setTotalPrice(cartItem.getTotalPrice());
        dto.setCreatedAt(cartItem.getCreatedAt());
        dto.setUpdatedAt(cartItem.getUpdatedAt());
        
        if (cartItem.getProduct() != null) {
            dto.setProduct(productMapper.toDTO(cartItem.getProduct()));
        }
        
        return dto;
    }
    
    public CartSummaryDTO toSummaryDTO(List<CartItem> cartItems) {
        if (cartItems == null) {
            return new CartSummaryDTO();
        }
        
        List<CartItemDTO> itemDTOs = cartItems.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
        
        return new CartSummaryDTO(itemDTOs);
    }
}