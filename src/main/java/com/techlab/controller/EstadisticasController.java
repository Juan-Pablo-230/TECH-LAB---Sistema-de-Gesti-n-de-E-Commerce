package com.techlab.controller;

import com.techlab.service.ProductoService;
import com.techlab.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/estadisticas")
@CrossOrigin(origins = "*")
public class EstadisticasController {
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private PedidoService pedidoService;
    
    @GetMapping
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProductos", productoService.listarProductos().size());
        stats.put("totalPedidos", pedidoService.listarPedidos().size());
        stats.put("productosBajoStock", productoService.productosConStockBajo(10).size());
        stats.put("productosBajoStockLista", productoService.productosConStockBajo(10));
        return stats;
    }
}