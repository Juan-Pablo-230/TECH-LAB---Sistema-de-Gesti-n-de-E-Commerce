# 🚀 TECH LAB - Sistema de Gestión de E-Commerce

## 📋 Descripción del Proyecto

TECH LAB es un sistema de gestión de e-commerce desarrollado como proyecto final para el curso de Java. Permite administrar productos, categorías, carrito de compras y pedidos, con un backend en Spring Boot y MySQL, y un frontend en HTML, CSS y JavaScript.

## 🛠️ Tecnologías Utilizadas

Java: OpenJDK 25.0.3
Spring Boot: 3.4.3
Spring Data JPA: 3.4.3
Hibernate: 6.6.8
MySQL: 8.0+
HTML5
CSS3
JavaScript
Maven: 3.9.6
Tomcat: 10.1.36
Lombok: 1.18.30
Gson

## Dependencias Principales 
Todas las dependencias se encuentran en el archivo *pom.xml*

## 🔧 Requisitos Previos
- **Open JDK 25.0.3 o superior**
- **Maven 3.9+**
- **MySQL 5.5+ / 8.0+** (con XAMPP o instalación independiente)

## 🚀 Instalación y Configuración

1️⃣ Clonar el repositorio (o descargar el proyecto).

2️⃣ Crear la base de datos en MySQL usando el archivo **database.sql**. Si quieres hacerlo de la terminal, usa **mysql -u root -p < database.sql**

3️⃣ Configurar application.properties
Edita el archivo src/main/resources/application.properties con tus credenciales de MySQL

4️⃣ Compilar el proyecto
mvn clean compile

5️⃣ Ejecutar el proyecto
mvn spring-boot:run

6️⃣ Acceder a la aplicación
http://tu-localhost/web/index.html