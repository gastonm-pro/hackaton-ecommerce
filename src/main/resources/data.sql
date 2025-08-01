-- Datos de ejemplo para nicho e-commerce
-- Este archivo se ejecuta automáticamente al iniciar la aplicación

-- Insertar usuarios de ejemplo
MERGE INTO users (id, username, email, password, first_name, last_name, role, created_at, updated_at) 
KEY(id) VALUES
(1, 'admin', 'admin@ecommerce.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'user', 'user@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Juan', 'Pérez', 'CUSTOMER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'maria', 'maria@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'María', 'García', 'CUSTOMER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar categorías de ejemplo
MERGE INTO categories (id, name, description, active, created_at, updated_at) 
KEY(id) VALUES
(1, 'Vinos Orgánicos', 'Vinos elaborados con uvas orgánicas, sin pesticidas ni aditivos químicos. Productos artesanales de pequeños productores.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Café de Especialidad', 'Café de alta calidad, tostado artesanalmente. Granos seleccionados de diferentes regiones con perfiles únicos de sabor.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Productos de Diseño', 'Objetos únicos creados por diseñadores independientes. Piezas exclusivas para el hogar y uso personal.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Artesanías', 'Productos hechos a mano por artesanos locales. Cada pieza es única y cuenta una historia de tradición y creatividad.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Aceites Gourmet', 'Aceites premium de oliva y otros frutos. Producción limitada con métodos tradicionales.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar productos de ejemplo
MERGE INTO products (id, name, description, price, stock, sku, featured, active, category_id, brand, created_at, updated_at) 
KEY(id) VALUES
(1, 'Malbec Reserva Orgánico 2020', 'Vino Malbec de altura, elaborado con uvas orgánicas certificadas. Crianza de 12 meses en barricas de roble francés. Notas a frutos rojos maduros, especias y taninos suaves. Ideal para acompañar carnes rojas y quesos curados.', 2800.00, 25, 'WINE-MALB-001', true, true, 1, 'Bodega Valle Secreto', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(2, 'Café Geisha Panamá Premium', 'Café de variedad Geisha, considerado uno de los mejores del mundo. Tostado medio que resalta sus notas florales y frutales. Proceso lavado que mantiene la pureza del grano. Edición limitada de 500 bolsas.', 3200.00, 15, 'COFFEE-GEI-001', true, true, 2, 'Tostadores Artesanales', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(3, 'Lámpara Colgante Bambú Zen', 'Lámpara de diseño minimalista elaborada con bambú sustentable. Iluminación cálida perfecta para espacios de relajación. Cada pieza es única debido a las vetas naturales del bambú. Incluye sistema de regulación de intensidad.', 4500.00, 8, 'DESIGN-LAMP-001', true, true, 3, 'EcoDesign Studio', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(4, 'Poncho Alpaca Andino', 'Poncho tejido a mano con lana de alpaca 100% natural. Técnica ancestral transmitida por generaciones. Colores naturales obtenidos con tintes vegetales. Suave, abrigado y resistente. Talla única.', 6800.00, 12, 'CRAFT-PON-001', false, true, 4, 'Tejedoras de los Andes', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(5, 'Aceite Oliva Extra Virgen Premium', 'Aceite de oliva extra virgen de primera prensada en frío. Aceitunas cosechadas a mano en el momento óptimo de maduración. Sabor intenso con notas frutales y picante equilibrado. Botella de vidrio oscuro 500ml.', 1200.00, 30, 'OIL-OLIVE-001', false, true, 5, 'Olivares del Sol', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(6, 'Cabernet Sauvignon Orgánico', 'Vino tinto de cuerpo medio, elaborado con métodos biodinámicos. Sin sulfitos agregados, fermentación con levaduras nativas. Notas a cassis, tabaco y chocolate. Perfecto para carnes asadas y platos especiados.', 2400.00, 20, 'WINE-CAB-001', false, true, 1, 'Bodega Verde', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(7, 'Café Blend Colombia Supremo', 'Mezcla de cafés colombianos de diferentes regiones. Tostado medio-oscuro que realza los sabores achocolatados y caramelizados. Cuerpo balanceado con acidez suave. Ideal para espresso y métodos de filtrado.', 1800.00, 40, 'COFFEE-COL-001', true, true, 2, 'Café de Origen', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(8, 'Maceta Cerámica Artesanal', 'Maceta de cerámica hecha a mano con técnicas tradicionales. Esmalte natural que cambia de color con la luz. Perfecta para plantas suculentas y pequeñas. Incluye plato recolector. Diámetro 15cm.', 850.00, 18, 'DESIGN-POT-001', false, true, 3, 'Cerámica Luna', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(9, 'Bufanda Alpaca Multicolor', 'Bufanda tejida con lana de alpaca baby, la más suave y fina. Diseño geométrico inspirado en motivos precolombinos. Tintes naturales de cochinilla y plantas andinas. Medidas: 180cm x 30cm.', 3200.00, 15, 'CRAFT-BUF-001', false, true, 4, 'Textiles Ancestrales', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(10, 'Aceite Palta Gourmet', 'Aceite de palta prensado en frío, rico en Omega 3 y vitaminas. Sabor suave y cremoso, ideal para ensaladas y platos fríos. Punto de humo alto, apto para cocción. Botella de vidrio 250ml con dosificador.', 1600.00, 22, 'OIL-AVO-001', false, true, 5, 'Aceites Puros', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar imágenes de productos (URLs de ejemplo)
INSERT INTO product_images (product_id, image_url) VALUES
(1, 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4'),
(1, 'https://images.unsplash.com/photo-1558618047-c8ae2bb0e3ba'),
(2, 'https://images.unsplash.com/photo-1447933601403-0c6688de566e'),
(2, 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e'),
(3, 'https://images.unsplash.com/photo-1524484485831-a92ffc0de03f'),
(3, 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d'),
(4, 'https://images.unsplash.com/photo-1594736797933-d0ca6ac5a92a'),
(5, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5'),
(6, 'https://images.unsplash.com/photo-1553361371-9b22f78e8b1d'),
(7, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085'),
(8, 'https://images.unsplash.com/photo-1416879595882-3373a0480b5b'),
(9, 'https://images.unsplash.com/photo-1544787219-7f47ccb76574'),
(10, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5');

-- Nota: Las contraseñas de ejemplo son: admin123, user123, maria123
-- Hash generado con BCrypt para 'password': $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.