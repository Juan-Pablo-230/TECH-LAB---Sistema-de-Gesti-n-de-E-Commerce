package com.techlab.controller;

import com.techlab.model.Producto;
import com.techlab.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping
    public List<Producto> listar() {
        return productoService.listarProductos();
    }
    
    @GetMapping("/{id}")
    public Producto obtener(@PathVariable int id) {
        return productoService.buscarPorId(id);
    }
    
    @PostMapping
    public Producto crear(@RequestBody Producto producto) {
        productoService.agregarProducto(producto);
        return producto;
    }
    
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable int id, @RequestBody Producto producto) {
        productoService.actualizarProducto(id, producto);
        return productoService.buscarPorId(id);
    }
    
    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable int id) {
        boolean eliminado = productoService.eliminarProducto(id);
        return eliminado ? "Producto eliminado" : "Producto no encontrado";
    }
}