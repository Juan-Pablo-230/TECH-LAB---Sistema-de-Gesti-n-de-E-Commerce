package com.techlab.controller;

import com.techlab.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@CrossOrigin(origins = "*")
public class CarritoController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @GetMapping
    public Map<Integer, Integer> obtener() {
        return pedidoService.getCarrito().getItems();
    }
    
    @PostMapping
    public Map<String, Object> agregar(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("📥 Request: " + request);
            
            // Obtener valores
            Object prodIdObj = request.get("productoId");
            Object cantObj = request.get("cantidad");
            
            System.out.println("📥 productoId: " + prodIdObj + " (tipo: " + 
                (prodIdObj != null ? prodIdObj.getClass().getSimpleName() : "null") + ")");
            System.out.println("📥 cantidad: " + cantObj + " (tipo: " + 
                (cantObj != null ? cantObj.getClass().getSimpleName() : "null") + ")");
            
            // Validar que no sean null
            if (prodIdObj == null) {
                response.put("error", "productoId es null. Request: " + request);
                response.put("success", false);
                return response;
            }
            
            if (cantObj == null) {
                response.put("error", "cantidad es null. Request: " + request);
                response.put("success", false);
                return response;
            }
            
            // Convertir a números
            int productoId;
            int cantidad;
            
            try {
                productoId = Integer.parseInt(prodIdObj.toString().trim());
                cantidad = Integer.parseInt(cantObj.toString().trim());
            } catch (NumberFormatException e) {
                response.put("error", "Error al convertir: productoId='" + prodIdObj + "', cantidad='" + cantObj + "'");
                response.put("success", false);
                return response;
            }
            
            System.out.println("✅ Producto ID: " + productoId + ", Cantidad: " + cantidad);
            
            // Validar
            if (productoId <= 0) {
                response.put("error", "ID de producto inválido: " + productoId);
                response.put("success", false);
                return response;
            }
            
            if (cantidad <= 0) {
                response.put("error", "Cantidad inválida: " + cantidad);
                response.put("success", false);
                return response;
            }
            
            // Agregar al carrito
            pedidoService.getCarrito().agregarItem(productoId, cantidad);
            
            response.put("mensaje", "Agregado al carrito");
            response.put("success", true);
            return response;
            
        } catch (Exception e) {
            response.put("error", "Error: " + e.getMessage());
            response.put("success", false);
            return response;
        }
    }
    
    @DeleteMapping("/{productoId}")
    public Map<String, Object> eliminar(@PathVariable int productoId) {
        pedidoService.getCarrito().eliminarItem(productoId);
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Eliminado del carrito");
        response.put("success", true);
        return response;
    }
    
    @DeleteMapping
    public Map<String, Object> vaciar() {
        pedidoService.getCarrito().vaciar();
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Carrito vaciado");
        response.put("success", true);
        return response;
    }
}