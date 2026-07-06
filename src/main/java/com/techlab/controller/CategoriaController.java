package com.techlab.controller;

import com.techlab.model.Categoria;
import com.techlab.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping
    public List<Categoria> listar() {
        return productoService.listarCategorias();
    }
    
    @PostMapping
    public Categoria crear(@RequestBody Categoria categoria) {
        productoService.agregarCategoria(categoria);
        return categoria;
    }
}