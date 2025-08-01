package com.ecommerce.controller;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
@Tag(name = "Categorías", description = "Endpoints públicos para consulta de categorías de productos")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @Operation(
        summary = "Obtener todas las categorías activas",
        description = "Devuelve una lista de todas las categorías activas disponibles"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.findActiveCategories();
        return ResponseEntity.ok(categories);
    }
    
    @Operation(
        summary = "Obtener categorías con conteo de productos",
        description = "Devuelve todas las categorías activas incluyendo el número de productos disponibles en cada una"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categorías con conteo obtenidas exitosamente")
    })
    @GetMapping("/with-count")
    public ResponseEntity<List<CategoryDTO>> getCategoriesWithProductCount() {
        List<CategoryDTO> categories = categoryService.getCategoriesWithProductCount();
        return ResponseEntity.ok(categories);
    }
    
    @Operation(
        summary = "Obtener categoría por ID",
        description = "Devuelve los detalles de una categoría específica por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría encontrada", 
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(
            @Parameter(description = "ID de la categoría") @PathVariable Long id) {
        return categoryService.findById(id)
            .map(category -> ResponseEntity.ok(category))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Obtener categoría por nombre",
        description = "Busca una categoría específica por su nombre exacto"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría encontrada", 
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    @GetMapping("/name/{name}")
    public ResponseEntity<CategoryDTO> getCategoryByName(
            @Parameter(description = "Nombre de la categoría") @PathVariable String name) {
        return categoryService.findByName(name)
            .map(category -> ResponseEntity.ok(category))
            .orElse(ResponseEntity.notFound().build());
    }
}