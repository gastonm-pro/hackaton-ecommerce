package com.ecommerce.service;

import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.dto.CartSummaryDTO;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.mapper.CartMapper;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {
    
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;
    
    public CartService(CartItemRepository cartItemRepository,
                      UserRepository userRepository,
                      ProductRepository productRepository,
                      CartMapper cartMapper) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartMapper = cartMapper;
    }
    
    public CartSummaryDTO getUserCart(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        return cartMapper.toSummaryDTO(cartItems);
    }
    
    public CartItemDTO addToCart(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        if (!product.getActive()) {
            throw new RuntimeException("Product is not active");
        }
        
        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + quantity;
            
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Insufficient stock for total quantity. Available: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
        } else {
            cartItem = new CartItem(user, product, quantity, product.getEffectivePrice());
        }
        
        CartItem savedCartItem = cartItemRepository.save(cartItem);
        return cartMapper.toDTO(savedCartItem);
    }
    
    public CartItemDTO updateCartItemQuantity(Long userId, Long cartItemId, Integer newQuantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found with id: " + cartItemId));
        
        if (!cartItem.getUser().getId().equals(userId)) {
            throw new RuntimeException("Cart item does not belong to user");
        }
        
        if (newQuantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }
        
        if (cartItem.getProduct().getStock() < newQuantity) {
            throw new RuntimeException("Insufficient stock. Available: " + cartItem.getProduct().getStock());
        }
        
        cartItem.setQuantity(newQuantity);
        CartItem updatedCartItem = cartItemRepository.save(cartItem);
        return cartMapper.toDTO(updatedCartItem);
    }
    
    public void removeFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found with id: " + cartItemId));
        
        if (!cartItem.getUser().getId().equals(userId)) {
            throw new RuntimeException("Cart item does not belong to user");
        }
        
        cartItemRepository.delete(cartItem);
    }
    
    public void removeProductFromCart(Long userId, Long productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }
    
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
    
    public Integer getCartItemCount(Long userId) {
        return cartItemRepository.countByUserId(userId);
    }
    
    public BigDecimal getCartTotal(Long userId) {
        BigDecimal total = cartItemRepository.getTotalByUserId(userId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public CartSummaryDTO calculateCartSummary(Long userId, String deliveryType) {
        CartSummaryDTO summary = getUserCart(userId);
        
        // Calculate shipping cost based on delivery type
        BigDecimal shippingCost = BigDecimal.ZERO;
        if ("SHIPPING".equals(deliveryType) && summary.getSubtotal().compareTo(BigDecimal.ZERO) > 0) {
            // Example shipping calculation - you can customize this
            shippingCost = new BigDecimal("150.00"); // Fixed shipping cost
        }
        
        summary.setShippingCost(shippingCost);
        return summary;
    }
    
    public boolean validateCartStock(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        for (CartItem item : cartItems) {
            if (item.getProduct().getStock() < item.getQuantity()) {
                return false;
            }
        }
        
        return true;
    }
}