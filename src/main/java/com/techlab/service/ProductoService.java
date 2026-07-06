package com.techlab.service;

import com.techlab.model.Producto;
import com.techlab.model.Categoria;
import com.techlab.model.Bebida;
import com.techlab.model.Comida;
import com.techlab.utils.Validador;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {
    private List<Producto> productos;
    private List<Categoria> categorias;
    private int contadorId = 1;  // ← CONTADOR MANUAL
    
    public ProductoService() {
        System.out.println("🔄 INICIALIZANDO ProductoService...");
        this.productos = new ArrayList<>();
        this.categorias = new ArrayList<>();
        inicializarCategorias();
        inicializarProductosDemo();
        System.out.println("✅ Productos cargados: " + productos.size());
    }
    
    private void inicializarCategorias() {
        categorias.add(new Categoria("Electrónica", "Productos tecnológicos y gadgets"));
        categorias.add(new Categoria("Alimentos", "Productos comestibles y gourmet"));
        categorias.add(new Categoria("Bebidas", "Bebidas y licores"));
        categorias.add(new Categoria("Ropa", "Prendas de vestir y accesorios"));
        categorias.add(new Categoria("Hogar", "Artículos para el hogar y decoración"));
    }
    
    private void inicializarProductosDemo() {
        Categoria electronica = categorias.get(0);
        Categoria alimentos = categorias.get(1);
        Categoria bebidas = categorias.get(2);
        
        // Productos con IDs asignados manualmente
        Producto p1 = new Producto("Smartphone X", "Teléfono inteligente de última generación", 
                                  899.99, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Smartphone+X", 10, electronica);
        p1.setId((long) contadorId++);
        productos.add(p1);
        
        Producto p2 = new Producto("Laptop Pro", "Laptop para profesionales", 
                                  1299.99, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Laptop+Pro", 5, electronica);
        p2.setId((long) contadorId++);
        productos.add(p2);
        
        Bebida p3 = new Bebida("Vino Tinto Reserva", "Vino tinto añejo", 
                                45.50, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Vino+Tinto", 20, bebidas, 0.75);
        p3.setId((long) contadorId++);
        productos.add(p3);
        
        Comida p4 = new Comida("Queso Gouda", "Queso holandés maduro", 
                                25.00, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Queso+Gouda", 15, alimentos, "31/12/2024");
        p4.setId((long) contadorId++);
        productos.add(p4);
        
        Producto p5 = new Producto("Auriculares Bluetooth", "Auriculares inalámbricos con cancelación de ruido", 
                                  79.99, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Auriculares", 25, electronica);
        p5.setId((long) contadorId++);
        productos.add(p5);
        
        Bebida p6 = new Bebida("Cerveza Artesanal", "Cerveza IPA premium", 
                                12.50, "https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Cerveza", 50, bebidas, 0.33);
        p6.setId((long) contadorId++);
        productos.add(p6);
        
        System.out.println("✅ Productos demo creados con IDs:");
        for (Producto p : productos) {
            System.out.println("   📦 ID: " + p.getId() + " - " + p.getNombre());
        }
    }
    
    public void agregarProducto(Producto p) {
        p.setId((long) contadorId++);
        productos.add(p);
        System.out.println("➕ Producto agregado: " + p.getNombre() + " (ID: " + p.getId() + ")");
    }
    
    public List<Producto> listarProductos() {
        System.out.println("📋 Listando productos. Total: " + productos.size());
        // Mostrar IDs para depuración
        for (Producto p : productos) {
            System.out.println("   📦 ID: " + p.getId() + " - " + p.getNombre());
        }
        return new ArrayList<>(productos);
    }
    
    public Producto buscarPorId(int id) {
        System.out.println("🔍 Buscando producto por ID: " + id);
        for (Producto p : productos) {
            System.out.println("   Comparando: " + p.getId() + " == " + id + "? " + (p.getId() == id));
            if (p.getId() == id) return p;
        }
        return null;
    }
    
    public List<Producto> buscarPorNombre(String nombre) {
        return productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    public List<Producto> buscarPorCategoria(int categoriaId) {
        return productos.stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getId() == categoriaId)
                .collect(Collectors.toList());
    }
    
    public boolean actualizarProducto(int id, Producto actualizado) {
        Producto existente = buscarPorId(id);
        if (existente == null) return false;
        
        if (actualizado.getNombre() != null && !actualizado.getNombre().isEmpty()) {
            existente.setNombre(actualizado.getNombre());
        }
        if (actualizado.getDescripcion() != null) {
            existente.setDescripcion(actualizado.getDescripcion());
        }
        if (Validador.esPrecioValido(actualizado.getPrecio())) {
            existente.setPrecio(actualizado.getPrecio());
        }
        if (actualizado.getImagenUrl() != null && !actualizado.getImagenUrl().isEmpty()) {
            existente.setImagenUrl(actualizado.getImagenUrl());
        }
        if (Validador.esStockValido(actualizado.getStock())) {
            existente.setStock(actualizado.getStock());
        }
        if (actualizado.getCategoria() != null) {
            existente.setCategoria(actualizado.getCategoria());
        }
        
        return true;
    }
    
    public boolean eliminarProducto(int id) {
        Producto p = buscarPorId(id);
        if (p == null) return false;
        return productos.remove(p);
    }
    
    public void agregarCategoria(Categoria categoria) {
        categorias.add(categoria);
    }
    
    public List<Categoria> listarCategorias() {
        return new ArrayList<>(categorias);
    }
    
    public Categoria buscarCategoriaPorId(int id) {
        for (Categoria c : categorias) {
            if (c.getId() == id) return c;
        }
        return null;
    }
    
    public List<Producto> productosConStockBajo(int minimo) {
        return productos.stream()
                .filter(p -> p.getStock() < minimo)
                .collect(Collectors.toList());
    }
}