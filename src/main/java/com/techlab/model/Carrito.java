package com.techlab.model;

import com.techlab.service.ProductoService;
import com.techlab.exception.StockInsuficienteException;
import java.util.HashMap;
import java.util.Map;

public class Carrito {
    private Map<Integer, Integer> items;
    private ProductoService productoService;
    
    public Carrito(ProductoService productoService) {
        this.items = new HashMap<>();
        this.productoService = productoService;
    }
    
    public void agregarItem(int productoId, int cantidad) {
        Producto p = productoService.buscarPorId(productoId);
        if (p == null) {
            throw new IllegalArgumentException("Producto no encontrado");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        if (cantidad > p.getStock()) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + p.getStock());
        }
        items.put(productoId, items.getOrDefault(productoId, 0) + cantidad);
        System.out.println("✅ " + p.getNombre() + " agregado al carrito. Cantidad: " + 
                          items.get(productoId));
    }
    
    public void eliminarItem(int productoId) {
        if (items.containsKey(productoId)) {
            Producto p = productoService.buscarPorId(productoId);
            items.remove(productoId);
            System.out.println("🗑️ " + (p != null ? p.getNombre() : "Producto") + 
                              " eliminado del carrito.");
        } else {
            System.out.println("Producto no encontrado en el carrito.");
        }
    }
    
    public void vaciar() {
        items.clear();
        System.out.println("Carrito vaciado.");
    }
    
    public Map<Integer, Integer> getItems() {
        return new HashMap<>(items);
    }
    
    public boolean estaVacio() {
        return items.isEmpty();
    }
    
    public void mostrarCarrito() {
        if (items.isEmpty()) {
            System.out.println("🛒 El carrito está vacío");
            return;
        }
        
        System.out.println("\n========================================");
        System.out.println("           🛒 CARRITO DE COMPRAS");
        System.out.println("========================================");
        double total = 0;
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            Producto p = productoService.buscarPorId(entry.getKey());
            if (p != null) {
                double subtotal = p.getPrecio() * entry.getValue();
                System.out.printf("  - %-20s x%3d = $%8.2f%n", 
                                 p.getNombre(), entry.getValue(), subtotal);
                total += subtotal;
            }
        }
        System.out.println("----------------------------------------");
        System.out.printf("  TOTAL: $%10.2f%n", total);
        System.out.println("========================================");
    }
    
    public Pedido convertirAPedido() throws StockInsuficienteException {
        if (items.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío");
        }
        
        Pedido pedido = new Pedido();
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            Producto p = productoService.buscarPorId(entry.getKey());
            if (p != null) {
                pedido.agregarLinea(new LineaPedido(p, entry.getValue()));
            }
        }
        
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        return pedido;
    }
}