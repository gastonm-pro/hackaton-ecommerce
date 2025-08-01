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
(1, 'Vinos Tintos', 'Vinos tintos de diferentes regiones y variedades. Desde Malbec hasta Cabernet Sauvignon, con cuerpo y taninos perfectos para cada ocasión.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Vinos Blancos', 'Vinos blancos frescos y aromáticos. Chardonnay, Sauvignon Blanc y variedades únicas que destacan por su elegancia y frescura.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Vinos Rosados', 'Vinos rosados delicados y versátiles. Perfectos para el verano y ocasiones especiales, con el equilibrio ideal entre frescura y sabor.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Vinos Espumantes', 'Champagne, Cava y espumantes artesanales. Burbujas finas y elegantes para celebraciones y momentos especiales.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Vinos Dulces', 'Vinos de postre y dulces naturales. Desde vinos tardíos hasta ice wines, perfectos para acompañar postres y quesos.', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar productos de ejemplo
MERGE INTO products (id, name, description, price, stock, sku, featured, active, category_id, brand, created_at, updated_at) 
KEY(id) VALUES
(1, 'Malbec Reserva Orgánico 2020', 'Vino Malbec de altura, elaborado con uvas orgánicas certificadas. Crianza de 12 meses en barricas de roble francés. Notas a frutos rojos maduros, especias y taninos suaves. Ideal para acompañar carnes rojas y quesos curados.', 2800.00, 25, 'WINE-MALB-001', true, true, 1, 'Bodega Valle Secreto', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(2, 'Chardonnay Premium 2021', 'Vino blanco elegante con crianza en barricas de roble francés. Notas a manzana verde, pera y vainilla. Acidez equilibrada y final persistente. Perfecto para mariscos y pescados.', 3200.00, 18, 'WINE-CHAR-001', true, true, 2, 'Viñedos del Alto', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(3, 'Rosé de Pinot Noir 2022', 'Vino rosado delicado elaborado con método de sangrado. Color salmón brillante, aromas a fresas y flores blancas. Fresco y equilibrado, ideal para el aperitivo y comidas ligeras.', 2200.00, 30, 'WINE-ROSE-001', true, true, 3, 'Bodega Rosada', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(4, 'Champagne Brut Réserve', 'Champagne tradicional con segunda fermentación en botella. Burbujas finas y persistentes, notas a brioche y frutas cítricas. Crianza de 24 meses sobre lías. Perfecto para celebraciones.', 6800.00, 12, 'WINE-CHAMP-001', false, true, 4, 'Champagne Dubois', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(5, 'Moscato d''Asti Dulce', 'Vino dulce natural con bajo contenido alcohólico. Aromas intensos a flores y melocotón. Burbujas suaves y final refrescante. Ideal como aperitivo o con postres.', 1800.00, 25, 'WINE-MOSC-001', false, true, 5, 'Viñas Dolci', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(6, 'Cabernet Sauvignon Orgánico', 'Vino tinto de cuerpo medio, elaborado con métodos biodinámicos. Sin sulfitos agregados, fermentación con levaduras nativas. Notas a cassis, tabaco y chocolate. Perfecto para carnes asadas y platos especiados.', 2400.00, 20, 'WINE-CAB-001', false, true, 1, 'Bodega Verde', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(7, 'Sauvignon Blanc Orgánico', 'Vino blanco fresco y aromático con fermentación en tanques de acero. Notas herbáceas, cítricos y frutas tropicales. Acidez vibrante y final limpio. Excelente con ensaladas y quesos de cabra.', 1900.00, 35, 'WINE-SAUV-001', true, true, 2, 'Viñedos Verdes', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(8, 'Merlot Roble Francés', 'Vino tinto suave y redondo con crianza de 8 meses en barricas. Taninos sedosos, notas a ciruela, vainilla y especias dulces. Versátil para acompañar carnes blancas y rojas.', 2100.00, 28, 'WINE-MERL-001', false, true, 1, 'Bodega Tradicional', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(9, 'Cava Brut Nature', 'Espumante español elaborado por método tradicional. Sin dosage, expresión pura de la uva. Burbujas elegantes, notas minerales y cítricas. Perfecto para maridajes gastronómicos.', 1600.00, 22, 'WINE-CAVA-001', false, true, 4, 'Cavas del Mediterráneo', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

(10, 'Late Harvest Riesling', 'Vino dulce de cosecha tardía, concentrado y aromático. Notas a miel, albaricoque y flores. Acidez equilibrada que balancea la dulzura. Ideal con foie gras y postres con frutas.', 3800.00, 15, 'WINE-LATE-001', false, true, 5, 'Viñedos del Valle', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar imágenes de productos (URLs de ejemplo)
INSERT INTO product_images (product_id, image_url) VALUES
-- Malbec Reserva Orgánico 2020
(1, 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4'),
(1, 'https://images.unsplash.com/photo-1558618047-c8ae2bb0e3ba'),
-- Chardonnay Premium 2021
(2, 'https://images.unsplash.com/photo-1551538827-9c037cb4f32a'),
(2, 'https://images.unsplash.com/photo-1596142332133-327dc1c71fb2'),
-- Rosé de Pinot Noir 2022
(3, 'https://images.unsplash.com/photo-1553361371-9b22f78e8b1d'),
(3, 'https://images.unsplash.com/photo-1571613316887-6f8d5cbf7ef7'),
-- Champagne Brut Réserve
(4, 'https://images.unsplash.com/photo-1569529465841-dfecdab7503b'),
(4, 'https://images.unsplash.com/photo-1547595628-c61a29f496f0'),
-- Moscato d'Asti Dulce
(5, 'https://images.unsplash.com/photo-1560963689-b5682b6440dc'),
(5, 'https://images.unsplash.com/photo-1515779689357-8b2b205287d3'),
-- Cabernet Sauvignon Orgánico
(6, 'https://images.unsplash.com/photo-1528823872057-9c018a7a7553'),
(6, 'https://images.unsplash.com/photo-1574870111867-089730e5a72b'),
-- Sauvignon Blanc Orgánico
(7, 'https://images.unsplash.com/photo-1573419634995-09213dcd0eb5'),
(7, 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3'),
-- Merlot Roble Francés
(8, 'https://images.unsplash.com/photo-1584464491033-06628f3a6b7b'),
(8, 'https://images.unsplash.com/photo-1598300042247-d088f8ab3a91'),
-- Cava Brut Nature
(9, 'https://images.unsplash.com/photo-1546171753-97d7676e4602'),
(9, 'https://images.unsplash.com/photo-1566041510639-8d95a2490bfb'),
-- Late Harvest Riesling
(10, 'https://images.unsplash.com/photo-1507434965515-61970f2bd7c6'),
(10, 'https://images.unsplash.com/photo-1596131397499-f8209ba1012e');

-- Nota: Las contraseñas de ejemplo son: admin123, user123, maria123
-- Hash generado con BCrypt para 'password': $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.