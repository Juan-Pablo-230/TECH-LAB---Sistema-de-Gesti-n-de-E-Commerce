package com.techlab.service;

import com.techlab.model.Pedido;
import com.techlab.model.LineaPedido;
import com.techlab.model.EstadoPedido;
import com.techlab.model.Carrito;
import com.techlab.model.Producto;
import com.techlab.exception.StockInsuficienteException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PedidoService {
    private List<Pedido> pedidos;
    private ProductoService productoService;
    private Carrito carrito;
    
    public PedidoService(ProductoService productoService) {
        this.pedidos = new ArrayList<>();
        this.productoService = productoService;
        this.carrito = new Carrito(productoService);
    }
    
    public Carrito getCarrito() {
        return carrito;
    }
    
    public Pedido crearPedidoDesdeCarrito() throws StockInsuficienteException {
        if (carrito.estaVacio()) {
            throw new IllegalStateException("El carrito está vacío");
        }
        
        Pedido pedido = carrito.convertirAPedido();
        pedidos.add(pedido);
        carrito.vaciar();
        return pedido;
    }
    
    public Pedido crearPedidoConLineas(List<LineaPedido> lineas) throws StockInsuficienteException {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos una línea");
        }
        
        // Validar stock
        for (LineaPedido linea : lineas) {
            Producto prod = linea.getProducto();
            if (linea.getCantidad() > prod.getStock()) {
                throw new StockInsuficienteException(
                    "Stock insuficiente para \"" + prod.getNombre() +
                    "\". Disponible: " + prod.getStock() +
                    ", solicitado: " + linea.getCantidad()
                );
            }
        }
        
        // Descontar stock
        for (LineaPedido linea : lineas) {
            Producto prod = linea.getProducto();
            prod.setStock(prod.getStock() - linea.getCantidad());
        }
        
        Pedido pedido = new Pedido();
        for (LineaPedido linea : lineas) {
            pedido.agregarLinea(linea);
        }
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        
        pedidos.add(pedido);
        return pedido;
    }
    
    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidos);
    }
    
    public List<Pedido> listarPedidosPorEstado(EstadoPedido estado) {
        return pedidos.stream()
                .filter(p -> p.getEstado() == estado)
                .collect(Collectors.toList());
    }
    
    public Pedido buscarPedidoPorId(int id) {
        for (Pedido p : pedidos) {
            if (p.getId() == id) return p;
        }
        return null;
    }
    
    public boolean actualizarEstadoPedido(int id, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarPedidoPorId(id);
        if (pedido == null) return false;
        
        // Validar transición de estados
        switch (nuevoEstado) {
            case CONFIRMADO:
                if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
                    throw new IllegalStateException("Solo se puede confirmar un pedido pendiente");
                }
                break;
            case ENVIADO:
                if (pedido.getEstado() != EstadoPedido.CONFIRMADO) {
                    throw new IllegalStateException("Solo se puede enviar un pedido confirmado");
                }
                break;
            case ENTREGADO:
                if (pedido.getEstado() != EstadoPedido.ENVIADO) {
                    throw new IllegalStateException("Solo se puede entregar un pedido enviado");
                }
                break;
            case CANCELADO:
                if (pedido.getEstado() == EstadoPedido.ENTREGADO || 
                    pedido.getEstado() == EstadoPedido.ENVIADO) {
                    throw new IllegalStateException("No se puede cancelar un pedido enviado o entregado");
                }
                break;
        }
        
        pedido.setEstado(nuevoEstado);
        System.out.println("✅ Estado actualizado a: " + nuevoEstado.getDescripcion());
        return true;
    }
    
    public List<Pedido> buscarPedidosPorProducto(int productoId) {
        return pedidos.stream()
                .filter(p -> p.getLineas().stream()
                        .anyMatch(l -> l.getProducto().getId() == productoId))
                .collect(Collectors.toList());
    }
}