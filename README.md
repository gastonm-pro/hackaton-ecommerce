# Nicho E-commerce Backend

Backend de plataforma de e-commerce para productos de autor y nicho desarrollado con Java Spring Boot.

## 🚀 Características

### Funcionalidades Principales
- **Gestión de Productos**: CRUD completo con soporte para imágenes, categorías, stock y descuentos
- **Gestión de Categorías**: Organización de productos por categorías
- **Carrito de Compras**: Agregar, actualizar, eliminar productos del carrito
- **Sistema de Órdenes**: Creación y gestión de órdenes con opciones de envío/retiro
- **Panel de Administración**: CRUD completo para productos y categorías
- **Autenticación JWT**: Sistema seguro de autenticación y autorización
- **Integración con IA**: Generación automática de nombres, descripciones y precios

### Características Técnicas
- API REST con documentación completa
- Base de datos MySQL con JPA/Hibernate
- Seguridad con Spring Security + JWT
- Validación de datos con Bean Validation
- Manejo de archivos e imágenes
- CORS configurado para frontend
- Logging y manejo de errores

## 🛠️ Stack Tecnológico

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** (Autenticación JWT)
- **Spring Data JPA** (Acceso a datos)
- **H2 Database** (Base de datos en memoria)
- **OpenAI Java Client** (Integración IA)
- **Maven** (Gestión de dependencias)

## 📋 Requisitos Previos

- Java 17 o superior
- Maven 3.6+
- Cuenta OpenAI (opcional, para funciones de IA)

## 🔧 Instalación y Configuración

### 1. Clonar el repositorio
```bash
git clone <repository-url>
cd nicho-ecommerce
```

### 2. Base de Datos
La aplicación utiliza **H2 Database en memoria**, por lo que no requiere instalación ni configuración adicional de base de datos. Los datos se crean automáticamente al iniciar la aplicación.

### 3. Configurar Variables de Entorno
Editar `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:nicho_ecommerce;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    username: sa
    password:

# JWT Configuration
jwt:
  secret: tuClaveSecretaMuySeguraAqui123456789
  expiration: 86400000 # 24 hours

# OpenAI Configuration (opcional)
openai:
  api-key: ${OPENAI_API_KEY:tu-api-key-aqui}
```

### 4. Instalar Dependencias y Ejecutar
```bash
# Instalar dependencias
mvn clean install

# Ejecutar aplicación
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

### 🗄️ Consola H2 Database
Accede a la consola de H2 para ver y administrar la base de datos:
- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:nicho_ecommerce`
- **Usuario**: `sa`
- **Contraseña**: (vacía)

## 📚 API Endpoints

### Autenticación
```
POST /api/auth/login          # Iniciar sesión
POST /api/auth/register       # Registrar usuario
GET  /api/auth/me            # Obtener usuario actual
```

### Productos (Público)
```
GET    /api/products                    # Listar productos activos
GET    /api/products/{id}              # Obtener producto por ID
GET    /api/products/featured          # Productos destacados
GET    /api/products/category/{id}     # Productos por categoría
GET    /api/products/search?q=texto    # Buscar productos
GET    /api/products/filter           # Filtrar productos
```

### Categorías (Público)
```
GET /api/categories              # Listar categorías activas
GET /api/categories/{id}         # Obtener categoría por ID
GET /api/categories/with-count   # Categorías con conteo de productos
```

### Carrito (Requiere autenticación)
```
GET    /api/cart                    # Obtener carrito del usuario
POST   /api/cart/add               # Agregar producto al carrito
PUT    /api/cart/update/{itemId}   # Actualizar cantidad
DELETE /api/cart/remove/{itemId}   # Eliminar producto del carrito
DELETE /api/cart/clear             # Vaciar carrito
```

### Órdenes (Requiere autenticación)
```
POST /api/orders/create          # Crear orden desde carrito
GET  /api/orders/my             # Mis órdenes
GET  /api/orders/my/{id}        # Obtener orden específica
PUT  /api/orders/cancel/{id}    # Cancelar orden
```

### Administración (Requiere rol ADMIN)
```
# Productos
GET    /api/admin/products              # Listar todos los productos
POST   /api/admin/products             # Crear producto
PUT    /api/admin/products/{id}        # Actualizar producto
DELETE /api/admin/products/{id}        # Eliminar producto

# Categorías
GET    /api/admin/categories           # Listar todas las categorías
POST   /api/admin/categories          # Crear categoría
PUT    /api/admin/categories/{id}     # Actualizar categoría
DELETE /api/admin/categories/{id}     # Eliminar categoría

# IA
POST /api/admin/ai/generate-product-name        # Generar nombre con IA
POST /api/admin/ai/generate-product-description # Generar descripción con IA
POST /api/admin/ai/generate-product-price      # Generar precio con IA

# Estadísticas
GET /api/admin/stats/sales            # Estadísticas de ventas
GET /api/admin/stats/order-status     # Estadísticas de órdenes
```

## 🔐 Autenticación

El sistema usa JWT para autenticación. Incluir el token en el header:
```
Authorization: Bearer <jwt-token>
```

### Roles de Usuario
- **CUSTOMER**: Usuarios normales (compras, carrito, órdenes)
- **ADMIN**: Administradores (gestión completa + funciones IA)

## 🗃️ Estructura de Base de Datos

### Entidades Principales
- **users**: Usuarios del sistema
- **categories**: Categorías de productos
- **products**: Productos del catálogo
- **cart_items**: Items en carrito de usuarios
- **orders**: Órdenes de compra
- **order_items**: Items de cada orden

## 🤖 Integración con IA

### Configuración OpenAI
1. Obtener API key de OpenAI
2. Configurar en `application.yml` o variable de entorno
3. Usar endpoints de administración para generar contenido

### Funciones Disponibles
- **Generar nombres de productos**: Basado en categoría y descripción
- **Generar descripciones**: Descripciones atractivas y comerciales
- **Sugerir precios**: Precios competitivos según categoría y descripción
- **Descripciones de categorías**: Contenido para páginas de categoría

## 📝 Ejemplos de Uso

### Registro de Usuario
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "juan123",
    "email": "juan@email.com",
    "password": "password123",
    "firstName": "Juan",
    "lastName": "Pérez"
  }'
```

### Agregar Producto al Carrito
```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "productId=1&quantity=2"
```

### Crear Producto (Admin)
```bash
curl -X POST http://localhost:8080/api/admin/products \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Vino Malbec Premium",
    "description": "Excelente vino de autor...",
    "price": 2500.00,
    "stock": 50,
    "category": {"id": 1},
    "featured": true,
    "active": true
  }'
```

## 🔍 Testing

### Datos de Prueba
El sistema incluye datos de prueba que se cargan automáticamente:
- Usuario admin: `admin/admin123`
- Usuario normal: `user/user123`
- Categorías de ejemplo
- Productos de muestra

### Endpoints de Salud
```
GET /actuator/health    # Estado de la aplicación
```

## 🚀 Deployment

### Variables de Entorno de Producción
```bash
export SPRING_PROFILES_ACTIVE=prod
# Para producción, cambiar a una base de datos persistente como PostgreSQL o MySQL
export DB_URL=jdbc:postgresql://production-db:5432/nicho_ecommerce
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export JWT_SECRET=production-jwt-secret-key
export OPENAI_API_KEY=your-openai-api-key
```

### Docker (Opcional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/nicho-ecommerce-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 📋 TODO / Roadmap

- [x] ✅ Sistema básico de productos y categorías
- [x] ✅ Autenticación JWT
- [x] ✅ Carrito de compras
- [x] ✅ Sistema de órdenes
- [x] ✅ Panel de administración
- [x] ✅ Integración con IA
- [ ] 🔄 Sistema de pagos (MercadoPago/Stripe)
- [ ] 🔄 Notificaciones por email
- [ ] 🔄 Sistema de reviews/calificaciones
- [ ] 🔄 Inventario avanzado
- [ ] 🔄 Reportes y analytics
- [ ] 🔄 API de terceros (shipping)

## 🤝 Contribución

1. Fork el proyecto
2. Crear feature branch (`git checkout -b feature/nueva-funcionalidad`)
3. Commit cambios (`git commit -am 'Agregar nueva funcionalidad'`)
4. Push al branch (`git push origin feature/nueva-funcionalidad`)
5. Crear Pull Request

## 📞 Soporte

Para reportar bugs o solicitar funcionalidades, crear un issue en el repositorio.

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver `LICENSE` para más detalles.