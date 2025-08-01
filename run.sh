#!/bin/bash

# Script para ejecutar el backend de nicho e-commerce

echo "🚀 Iniciando Nicho E-commerce Backend..."

# Verificar que Java esté instalado
if ! command -v java &> /dev/null; then
    echo "❌ Java no está instalado. Por favor instala Java 17 o superior."
    exit 1
fi

# Verificar que Maven esté instalado
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven no está instalado. Por favor instala Maven 3.6+."
    exit 1
fi

# Base de datos H2 en memoria - no requiere instalación adicional
echo "💾 Usando base de datos H2 en memoria"

echo "📦 Instalando dependencias..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Dependencias instaladas correctamente"
else
    echo "❌ Error al instalar dependencias"
    exit 1
fi

echo "🗄️  Configuración de base de datos H2:"
echo "   - Base de datos en memoria (no requiere instalación)"
echo "   - Consola H2 disponible en: http://localhost:8080/h2-console"
echo "   - URL JDBC: jdbc:h2:mem:nicho_ecommerce"

echo "🔧 Configuración JWT: usando clave por defecto (cambiar en producción)"

echo "🤖 Configuración IA: para usar OpenAI, configura OPENAI_API_KEY"

echo "🌟 Iniciando aplicación en puerto 8080..."
echo "📚 API disponible en: http://localhost:8080"
echo "🗄️  Consola H2: http://localhost:8080/h2-console"
echo "👤 Usuario admin: admin / admin123"
echo "👤 Usuario test: user / user123"

mvn spring-boot:run