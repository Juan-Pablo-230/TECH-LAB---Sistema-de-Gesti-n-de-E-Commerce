package com.techlab.controller;

import com.techlab.model.EstadoPedido;
import com.techlab.model.LineaPedido;
import com.techlab.model.Pedido;
import com.techlab.model.Producto;
import com.techlab.service.PedidoService;
import com.techlab.service.ProductoService;
import com.techlab.exception.StockInsuficienteException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping
    public List<Pedido> listar() {
        return pedidoService.listarPedidos();
    }
    
    @PostMapping
    public Pedido crear(@RequestBody Map<String, Object> request) throws StockInsuficienteException {
        @SuppressWarnings("unchecked")
        List<Map<String, Integer>> lineasData = (List<Map<String, Integer>>) request.get("lineas");
        
        List<LineaPedido> lineas = new ArrayList<>();
        for (Map<String, Integer> data : lineasData) {
            int productoId = data.get("productoId");
            int cantidad = data.get("cantidad");
            Producto p = productoService.buscarPorId(productoId);
            if (p != null) {
                lineas.add(new LineaPedido(p, cantidad));
            }
        }
        
        return pedidoService.crearPedidoConLineas(lineas);
    }
    
    @PutMapping("/{id}/estado")
    public String actualizarEstado(@PathVariable int id, @RequestBody Map<String, String> request) {
        String estadoStr = request.get("estado");
        EstadoPedido nuevoEstado = EstadoPedido.valueOf(estadoStr);
        boolean actualizado = pedidoService.actualizarEstadoPedido(id, nuevoEstado);
        return actualizado ? "Estado actualizado" : "Error al actualizar estado";
    }
}