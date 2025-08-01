package com.ecommerce.controller;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.service.AIService;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administración", description = "Endpoints exclusivos para administradores - gestión completa de productos, categorías, AI y estadísticas")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private AIService aiService;
    
    // Product Management
    @Operation(
        summary = "[ADMIN] Obtener todos los productos",
        description = "Devuelve todos los productos (activos e inactivos) con paginación para administración"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado - se requiere rol ADMIN")
    })
    @GetMapping("/products")
    public ResponseEntity<Page<ProductDTO>> getAllProductsAdmin(
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Dirección del ordenamiento") @RequestParam(defaultValue = "desc") String sortDirection) {
        
        Page<ProductDTO> products = productService.findAllProducts(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "[ADMIN] Crear nuevo producto",
        description = "Crea un nuevo producto en el sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto creado exitosamente", 
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error en los datos del producto"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        try {
            ProductDTO createdProduct = productService.createProduct(productDTO);
            return ResponseEntity.ok(createdProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Actualizar producto",
        description = "Actualiza un producto existente por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en los datos o producto no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(
            @Parameter(description = "ID del producto") @PathVariable Long id, 
            @Valid @RequestBody ProductDTO productDTO) {
        try {
            ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Eliminar producto",
        description = "Elimina un producto del sistema permanentemente"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto eliminado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al eliminar producto"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(
            @Parameter(description = "ID del producto a eliminar") @PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok().body("Product deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Cambiar estado del producto",
        description = "Activa o desactiva un producto (toggle entre activo/inactivo)"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado cambiado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/products/{id}/toggle-status")
    public ResponseEntity<?> toggleProductStatus(
            @Parameter(description = "ID del producto") @PathVariable Long id) {
        try {
            ProductDTO product = productService.toggleProductStatus(id);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Marcar/desmarcar producto como destacado",
        description = "Cambia el estado destacado de un producto"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado destacado cambiado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/products/{id}/toggle-featured")
    public ResponseEntity<?> toggleFeaturedStatus(
            @Parameter(description = "ID del producto") @PathVariable Long id) {
        try {
            ProductDTO product = productService.toggleFeaturedStatus(id);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Actualizar stock del producto",
        description = "Actualiza la cantidad en inventario de un producto"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Producto no encontrado o stock inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/products/{id}/stock")
    public ResponseEntity<?> updateProductStock(
            @Parameter(description = "ID del producto") @PathVariable Long id, 
            @Parameter(description = "Nueva cantidad en stock") @RequestParam Integer stock) {
        try {
            ProductDTO product = productService.updateStock(id, stock);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Category Management
    @Operation(
        summary = "[ADMIN] Obtener todas las categorías",
        description = "Devuelve todas las categorías (activas e inactivas) para administración"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDTO>> getAllCategoriesAdmin() {
        List<CategoryDTO> categories = categoryService.findAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @Operation(
        summary = "[ADMIN] Crear nueva categoría",
        description = "Crea una nueva categoría en el sistema"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en los datos de la categoría"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/categories")
    public ResponseEntity<?> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        try {
            CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
            return ResponseEntity.ok(createdCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Actualizar categoría",
        description = "Actualiza una categoría existente por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en los datos o categoría no encontrada"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(
            @Parameter(description = "ID de la categoría") @PathVariable Long id, 
            @Valid @RequestBody CategoryDTO categoryDTO) {
        try {
            CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);
            return ResponseEntity.ok(updatedCategory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Eliminar categoría",
        description = "Elimina una categoría del sistema permanentemente"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría eliminada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error al eliminar categoría o tiene productos asociados"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(
            @Parameter(description = "ID de la categoría a eliminar") @PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok().body("Category deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/categories/{id}/toggle-status")
    public ResponseEntity<?> toggleCategoryStatus(@PathVariable Long id) {
        try {
            CategoryDTO category = categoryService.toggleCategoryStatus(id);
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // AI Content Generation
    @Operation(
        summary = "[ADMIN] Generar nombre de producto con IA",
        description = "Utiliza IA para generar un nombre atractivo para un producto basado en categoría y descripción"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Nombre generado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en la generación o parámetros inválidos"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/ai/generate-product-name")
    public ResponseEntity<?> generateProductName(
            @Parameter(description = "Categoría del producto") @RequestParam String category,
            @Parameter(description = "Descripción del producto") @RequestParam String description,
            @Parameter(description = "Marca del producto (opcional)") @RequestParam(required = false) String brand) {
        try {
            String generatedName = aiService.generateProductName(category, description, brand);
            return ResponseEntity.ok(Map.of("generatedName", generatedName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Generar descripción de producto con IA",
        description = "Utiliza IA para generar una descripción detallada y atractiva para un producto"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Descripción generada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en la generación"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/ai/generate-product-description")
    public ResponseEntity<?> generateProductDescription(
            @Parameter(description = "Nombre del producto") @RequestParam String productName,
            @Parameter(description = "Categoría del producto") @RequestParam String category,
            @Parameter(description = "Marca del producto (opcional)") @RequestParam(required = false) String brand) {
        try {
            String generatedDescription = aiService.generateProductDescription(productName, category, brand);
            return ResponseEntity.ok(Map.of("generatedDescription", generatedDescription));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Generar precio de producto con IA",
        description = "Utiliza IA para sugerir un precio competitivo basado en el producto y mercado"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Precio generado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Error en la generación"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @PostMapping("/ai/generate-product-price")
    public ResponseEntity<?> generateProductPrice(
            @Parameter(description = "Nombre del producto") @RequestParam String productName,
            @Parameter(description = "Categoría del producto") @RequestParam String category,
            @Parameter(description = "Descripción del producto") @RequestParam String description) {
        try {
            BigDecimal generatedPrice = aiService.generateProductPrice(productName, category, description);
            return ResponseEntity.ok(Map.of("generatedPrice", generatedPrice));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/ai/generate-category-description")
    public ResponseEntity<?> generateCategoryDescription(@RequestParam String categoryName) {
        try {
            String generatedDescription = aiService.generateCategoryDescription(categoryName);
            return ResponseEntity.ok(Map.of("generatedDescription", generatedDescription));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Statistics and Reports
    @Operation(
        summary = "[ADMIN] Obtener estadísticas de ventas",
        description = "Devuelve estadísticas de ventas en un rango de fechas específico"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente"),
        @ApiResponse(responseCode = "400", description = "Formato de fecha inválido"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/stats/sales")
    public ResponseEntity<?> getSalesStatistics(
            @Parameter(description = "Fecha de inicio (YYYY-MM-DDTHH:mm:ss)") @RequestParam String startDate,
            @Parameter(description = "Fecha de fin (YYYY-MM-DDTHH:mm:ss)") @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            Long orderCount = orderService.getOrderCountByDateRange(start, end);
            BigDecimal totalSales = orderService.getTotalSalesByDateRange(start, end);
            
            return ResponseEntity.ok(Map.of(
                "orderCount", orderCount,
                "totalSales", totalSales,
                "period", Map.of("startDate", startDate, "endDate", endDate)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/stats/order-status")
    public ResponseEntity<?> getOrderStatusStatistics() {
        try {
            List<Object[]> stats = orderService.getOrderStatusStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Operation(
        summary = "[ADMIN] Obtener productos más populares",
        description = "Devuelve una lista de los productos más vendidos para análisis administrativo"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos populares obtenida exitosamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    @GetMapping("/stats/popular-products")
    public ResponseEntity<List<ProductDTO>> getPopularProducts(
            @Parameter(description = "Número máximo de productos a retornar") @RequestParam(defaultValue = "10") int limit) {
        List<ProductDTO> products = productService.getPopularProducts(limit);
        return ResponseEntity.ok(products);
    }
}