package com.ecommerce.service;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AIService {
    
    private final OpenAiService openAiService;
    
    public AIService(@Value("${openai.api-key}") String apiKey) {
        if (!"your-openai-api-key-here".equals(apiKey) && apiKey != null && !apiKey.isEmpty()) {
            this.openAiService = new OpenAiService(apiKey);
        } else {
            this.openAiService = null;
        }
    }
    
    public String generateProductName(String category, String description, String brand) {
        if (openAiService == null) {
            return generateFallbackProductName(category, brand);
        }
        
        try {
            String prompt = String.format(
                "Genera un nombre atractivo y comercial para un producto de %s. " +
                "Marca: %s. Descripción: %s. " +
                "El nombre debe ser conciso, llamativo y apropiado para e-commerce. " +
                "Responde solo con el nombre del producto, sin explicaciones.",
                category, brand != null ? brand : "sin marca específica", description
            );
            
            ChatMessage message = new ChatMessage(ChatMessageRole.USER.value(), prompt);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-3.5-turbo")
                .messages(List.of(message))
                .maxTokens(50)
                .temperature(0.7)
                .build();
            
            String response = openAiService.createChatCompletion(request)
                .getChoices().get(0).getMessage().getContent().trim();
            
            return response.replaceAll("\"", ""); // Remove quotes if present
            
        } catch (Exception e) {
            return generateFallbackProductName(category, brand);
        }
    }
    
    public String generateProductDescription(String productName, String category, String brand) {
        if (openAiService == null) {
            return generateFallbackProductDescription(productName, category);
        }
        
        try {
            String prompt = String.format(
                "Escribe una descripción atractiva y detallada para el producto '%s' de la categoría %s. " +
                "Marca: %s. " +
                "La descripción debe ser convincente para e-commerce, destacar beneficios y características únicas. " +
                "Máximo 200 palabras. No incluyas precio.",
                productName, category, brand != null ? brand : "artesanal"
            );
            
            ChatMessage message = new ChatMessage(ChatMessageRole.USER.value(), prompt);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-3.5-turbo")
                .messages(List.of(message))
                .maxTokens(250)
                .temperature(0.8)
                .build();
            
            return openAiService.createChatCompletion(request)
                .getChoices().get(0).getMessage().getContent().trim();
            
        } catch (Exception e) {
            return generateFallbackProductDescription(productName, category);
        }
    }
    
    public BigDecimal generateProductPrice(String productName, String category, String description) {
        if (openAiService == null) {
            return generateFallbackProductPrice(category);
        }
        
        try {
            String prompt = String.format(
                "Sugiere un precio competitivo en pesos argentinos para el producto '%s' de la categoría %s. " +
                "Descripción: %s. " +
                "Considera que es un producto de nicho/artesanal. " +
                "Responde solo con el número, sin símbolo de moneda ni texto adicional.",
                productName, category, description
            );
            
            ChatMessage message = new ChatMessage(ChatMessageRole.USER.value(), prompt);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-3.5-turbo")
                .messages(List.of(message))
                .maxTokens(20)
                .temperature(0.5)
                .build();
            
            String response = openAiService.createChatCompletion(request)
                .getChoices().get(0).getMessage().getContent().trim();
            
            // Parse the response to get a valid price
            String cleanResponse = response.replaceAll("[^0-9.]", "");
            return new BigDecimal(cleanResponse);
            
        } catch (Exception e) {
            return generateFallbackProductPrice(category);
        }
    }
    
    public String generateCategoryDescription(String categoryName) {
        if (openAiService == null) {
            return generateFallbackCategoryDescription(categoryName);
        }
        
        try {
            String prompt = String.format(
                "Escribe una descripción atractiva para la categoría de productos '%s'. " +
                "Debe ser apropiada para un e-commerce de productos de nicho y artesanales. " +
                "Máximo 100 palabras.",
                categoryName
            );
            
            ChatMessage message = new ChatMessage(ChatMessageRole.USER.value(), prompt);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-3.5-turbo")
                .messages(List.of(message))
                .maxTokens(150)
                .temperature(0.7)
                .build();
            
            return openAiService.createChatCompletion(request)
                .getChoices().get(0).getMessage().getContent().trim();
            
        } catch (Exception e) {
            return generateFallbackCategoryDescription(categoryName);
        }
    }
    
    // Fallback methods when AI service is not available
    private String generateFallbackProductName(String category, String brand) {
        String brandPrefix = brand != null ? brand + " " : "";
        return brandPrefix + category + " Premium";
    }
    
    private String generateFallbackProductDescription(String productName, String category) {
        return String.format(
            "Descubre la calidad excepcional de %s. " +
            "Este producto de %s ha sido cuidadosamente seleccionado por su calidad superior y características únicas. " +
            "Ideal para quienes buscan productos artesanales y de autor. " +
            "Experimenta la diferencia que hace la atención al detalle y la pasión por la excelencia.",
            productName, category.toLowerCase()
        );
    }
    
    private BigDecimal generateFallbackProductPrice(String category) {
        // Basic price suggestions based on category
        return switch (category.toLowerCase()) {
            case "vinos", "wine" -> new BigDecimal("2500.00");
            case "café", "coffee" -> new BigDecimal("1800.00");
            case "diseño", "design" -> new BigDecimal("3200.00");
            case "artesanías", "crafts" -> new BigDecimal("1500.00");
            default -> new BigDecimal("2000.00");
        };
    }
    
    private String generateFallbackCategoryDescription(String categoryName) {
        return String.format(
            "Explora nuestra selección exclusiva de %s. " +
            "Productos cuidadosamente seleccionados que representan lo mejor en calidad y diseño. " +
            "Cada artículo cuenta una historia única de pasión y dedicación artesanal.",
            categoryName.toLowerCase()
        );
    }
}