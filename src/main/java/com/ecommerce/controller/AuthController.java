package com.ecommerce.controller;

import com.ecommerce.dto.UserDTO;
import com.ecommerce.dto.auth.AuthResponse;
import com.ecommerce.dto.auth.LoginRequest;
import com.ecommerce.dto.auth.RegisterRequest;
import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtil;
import com.ecommerce.service.UserService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Autenticación", description = "Endpoints para registro, login y gestión de autenticación de usuarios")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Operation(
        summary = "Iniciar sesión",
        description = "Autentica un usuario con nombre de usuario/email y contraseña, devuelve un token JWT"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login exitoso", 
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Credenciales inválidas")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userRepository.findByUsernameOrEmail(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            String jwt = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), user.getId());
            
            UserDTO userDTO = userService.findById(user.getId()).orElseThrow();
            
            return ResponseEntity.ok(new AuthResponse(jwt, userDTO));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid username or password");
        }
    }
    
    @Operation(
        summary = "Registrar nuevo usuario",
        description = "Crea una nueva cuenta de usuario y devuelve un token JWT automáticamente"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Registro exitoso", 
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Error en el registro - username o email ya existen")
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (userService.existsByUsername(registerRequest.getUsername())) {
                return ResponseEntity.badRequest().body("Username is already taken!");
            }
            
            if (userService.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.badRequest().body("Email is already in use!");
            }
            
            UserDTO userDTO = userService.registerUser(registerRequest);
            
            User user = userRepository.findById(userDTO.getId()).orElseThrow();
            String jwt = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), user.getId());
            
            return ResponseEntity.ok(new AuthResponse(jwt, userDTO));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }
    
    @Operation(
        summary = "Obtener información del usuario actual",
        description = "Devuelve la información del usuario autenticado basado en el token JWT"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información del usuario obtenida exitosamente", 
                    content = @Content(schema = @Schema(implementation = UserDTO.class))),
        @ApiResponse(responseCode = "400", description = "Error obteniendo información del usuario"),
        @ApiResponse(responseCode = "401", description = "Token inválido o expirado")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            String username = authentication.getName();
            UserDTO userDTO = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            return ResponseEntity.ok(userDTO);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error getting user info: " + e.getMessage());
        }
    }
    
    @Operation(
        summary = "Verificar disponibilidad de username",
        description = "Verifica si un nombre de usuario está disponible para registro"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación completada")
    })
    @PostMapping("/check-username")
    public ResponseEntity<?> checkUsername(
            @Parameter(description = "Nombre de usuario a verificar") @RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return ResponseEntity.ok().body(new UsernameCheckResponse(exists));
    }
    
    @Operation(
        summary = "Verificar disponibilidad de email",
        description = "Verifica si un email está disponible para registro"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación completada")
    })
    @PostMapping("/check-email")
    public ResponseEntity<?> checkEmail(
            @Parameter(description = "Email a verificar") @RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok().body(new EmailCheckResponse(exists));
    }
    
    // Inner classes for responses
    public static class UsernameCheckResponse {
        private boolean exists;
        
        public UsernameCheckResponse(boolean exists) {
            this.exists = exists;
        }
        
        public boolean isExists() { return exists; }
        public void setExists(boolean exists) { this.exists = exists; }
    }
    
    public static class EmailCheckResponse {
        private boolean exists;
        
        public EmailCheckResponse(boolean exists) {
            this.exists = exists;
        }
        
        public boolean isExists() { return exists; }
        public void setExists(boolean exists) { this.exists = exists; }
    }
}