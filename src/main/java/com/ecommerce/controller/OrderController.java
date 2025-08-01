package com.ecommerce.controller;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.security.JwtUtil;
import com.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
@Tag(name = "Órdenes", description = "Gestión de órdenes de compra - endpoints para clientes y administradores")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("Invalid token");
    }
    
    @Operation(
        summary = "Crear nueva orden",
        description = "Crea una nueva orden a partir del carrito actual del usuario"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Orden creada exitosamente", 
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error al crear orden - carrito vacío o datos inválidos"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> createOrder(
            @Parameter(description = "Tipo de entrega (PICKUP, SHIPPING)") @RequestParam String deliveryType,
            @Parameter(description = "Dirección de envío (requerida para SHIPPING)") @RequestParam(required = false) String shippingAddress,
            @Parameter(description = "Notas adicionales para la orden") @RequestParam(required = false) String notes,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Order.DeliveryType delivery = Order.DeliveryType.valueOf(deliveryType.toUpperCase());
            
            if (delivery == Order.DeliveryType.SHIPPING && (shippingAddress == null || shippingAddress.trim().isEmpty())) {
                return ResponseEntity.badRequest().body("Shipping address is required for delivery orders");
            }
            
            OrderDTO order = orderService.createOrderFromCart(userId, delivery, shippingAddress, notes);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Obtener mis órdenes",
        description = "Devuelve todas las órdenes del usuario autenticado con paginación"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de órdenes obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getMyOrders(
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Page<OrderDTO> orders = orderService.getUserOrders(userId, page, size);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @Operation(
        summary = "Obtener orden específica",
        description = "Devuelve los detalles de una orden específica del usuario"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Orden encontrada", 
                    content = @Content(schema = @Schema(implementation = OrderDTO.class))),
        @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/my/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<OrderDTO> getMyOrderById(
            @Parameter(description = "ID de la orden") @PathVariable Long orderId,
            HttpServletRequest request) {
        try {
            // TODO: Add validation to ensure user can only access their own orders
            return orderService.findById(orderId)
                .map(order -> ResponseEntity.ok(order))
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/number/{orderNumber}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<OrderDTO> getOrderByNumber(@PathVariable String orderNumber) {
        return orderService.findByOrderNumber(orderNumber)
            .map(order -> ResponseEntity.ok(order))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/cancel/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> cancelOrder(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        try {
            // TODO: Add validation to ensure user can only cancel their own orders (unless admin)
            OrderDTO order = orderService.cancelOrder(orderId);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Admin endpoints
    @Operation(
        summary = "[ADMIN] Obtener todas las órdenes",
        description = "Devuelve todas las órdenes del sistema para administración"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de órdenes obtenida exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - se requiere rol ADMIN")
    })
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "20") int size) {
        Page<OrderDTO> orders = orderService.getAllOrders(page, size);
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDTO>> getOrdersByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            Page<OrderDTO> orders = orderService.getOrdersByStatus(orderStatus, page, size);
            return ResponseEntity.ok(orders);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @Operation(
        summary = "[ADMIN] Actualizar estado de orden",
        description = "Actualiza el estado de una orden (PENDING, CONFIRMED, PREPARING, READY, DELIVERED, CANCELLED)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Estado inválido o orden no encontrada"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/admin/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(
            @Parameter(description = "ID de la orden") @PathVariable Long orderId,
            @Parameter(description = "Nuevo estado de la orden") @RequestParam String status) {
        try {
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            OrderDTO order = orderService.updateOrderStatus(orderId, newStatus);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}