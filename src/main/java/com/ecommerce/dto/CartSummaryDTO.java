package com.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartSummaryDTO {
    private List<CartItemDTO> items;
    private Integer totalItems;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal total;
    
    // Constructors
    public CartSummaryDTO() {}
    
    public CartSummaryDTO(List<CartItemDTO> items) {
        this.items = items;
        this.totalItems = items.stream().mapToInt(CartItemDTO::getQuantity).sum();
        this.subtotal = items.stream()
            .map(CartItemDTO::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.shippingCost = BigDecimal.ZERO; // Se calculará según el tipo de envío
        this.total = subtotal.add(shippingCost);
    }
    
    // Getters and Setters
    public List<CartItemDTO> getItems() { return items; }
    public void setItems(List<CartItemDTO> items) { this.items = items; }
    
    public Integer getTotalItems() { return totalItems; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    
    public BigDecimal getShippingCost() { return shippingCost; }
    public void setShippingCost(BigDecimal shippingCost) { 
        this.shippingCost = shippingCost;
        if (subtotal != null) {
            this.total = subtotal.add(shippingCost);
        }
    }
    
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}