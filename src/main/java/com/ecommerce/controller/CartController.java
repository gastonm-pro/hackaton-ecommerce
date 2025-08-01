package com.ecommerce.controller;

import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.dto.CartSummaryDTO;
import com.ecommerce.security.JwtUtil;
import com.ecommerce.service.CartService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
@Tag(name = "Carrito de Compras", description = "Endpoints para gestión del carrito de compras - requiere autenticación")
@SecurityRequirement(name = "bearerAuth")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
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
        summary = "Obtener carrito del usuario",
        description = "Devuelve el carrito completo del usuario autenticado con todos sus items"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Carrito obtenido exitosamente", 
                    content = @Content(schema = @Schema(implementation = CartSummaryDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error al obtener el carrito"),
        @ApiResponse(responseCode = "401", description = "Token inválido o usuario no autenticado")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<CartSummaryDTO> getUserCart(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            CartSummaryDTO cart = cartService.getUserCart(userId);
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @Operation(
        summary = "Agregar producto al carrito",
        description = "Añade un producto al carrito del usuario o actualiza la cantidad si ya existe"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto agregado al carrito exitosamente", 
                    content = @Content(schema = @Schema(implementation = CartItemDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error al agregar producto - producto no disponible o cantidad inválida"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> addToCart(
            @Parameter(description = "ID del producto a agregar") @RequestParam Long productId,
            @Parameter(description = "Cantidad del producto") @RequestParam Integer quantity,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            CartItemDTO cartItem = cartService.addToCart(userId, productId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Actualizar cantidad de item en carrito",
        description = "Modifica la cantidad de un item específico en el carrito. Si la cantidad es 0, elimina el item."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cantidad actualizada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al actualizar - item no encontrado o cantidad inválida"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @PutMapping("/update/{cartItemId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> updateCartItemQuantity(
            @Parameter(description = "ID del item en el carrito") @PathVariable Long cartItemId,
            @Parameter(description = "Nueva cantidad (0 para eliminar)") @RequestParam Integer quantity,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            CartItemDTO cartItem = cartService.updateCartItemQuantity(userId, cartItemId, quantity);
            if (cartItem == null) {
                return ResponseEntity.ok().body("Item removed from cart");
            }
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Eliminar item del carrito",
        description = "Elimina completamente un item específico del carrito"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item eliminado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al eliminar - item no encontrado"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @DeleteMapping("/remove/{cartItemId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> removeFromCart(
            @Parameter(description = "ID del item a eliminar") @PathVariable Long cartItemId,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            cartService.removeFromCart(userId, cartItemId);
            return ResponseEntity.ok().body("Item removed from cart");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Eliminar producto del carrito",
        description = "Elimina todas las instancias de un producto específico del carrito"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto eliminado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al eliminar producto"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @DeleteMapping("/remove-product/{productId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> removeProductFromCart(
            @Parameter(description = "ID del producto a eliminar") @PathVariable Long productId,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            cartService.removeProductFromCart(userId, productId);
            return ResponseEntity.ok().body("Product removed from cart");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Vaciar carrito",
        description = "Elimina todos los items del carrito del usuario"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Carrito vaciado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al vaciar carrito"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @DeleteMapping("/clear")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> clearCart(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            cartService.clearCart(userId);
            return ResponseEntity.ok().body("Cart cleared");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "Obtener cantidad de items en carrito",
        description = "Devuelve el número total de items en el carrito del usuario"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cantidad obtenida exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al obtener cantidad"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Integer> getCartItemCount(HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Integer count = cartService.getCartItemCount(userId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @Operation(
        summary = "Obtener resumen del carrito",
        description = "Devuelve un resumen completo del carrito incluyendo totales y costos de envío"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resumen obtenido exitosamente", 
                    content = @Content(schema = @Schema(implementation = CartSummaryDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error al obtener resumen"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<CartSummaryDTO> getCartSummary(
            @Parameter(description = "Tipo de entrega (PICKUP, DELIVERY)") @RequestParam(defaultValue = "PICKUP") String deliveryType,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            CartSummaryDTO summary = cartService.calculateCartSummary(userId, deliveryType);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}