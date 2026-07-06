package com.techlab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "productos")
@Inheritance(strategy = InheritanceType.JOINED)
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // ← ESTO ES CLAVE
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    private String descripcion;
    
    @Column(nullable = false)
    private Double precio;
    
    private String imagenUrl;
    
    @Column(nullable = false)
    private Integer stock;
    
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    
    @Column(name = "tipo_producto")
    private String tipoProducto;
    
    public Producto() {}
    
    public Producto(String nombre, String descripcion, Double precio, 
                   String imagenUrl, Integer stock, Categoria categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.imagenUrl = imagenUrl;
        this.stock = stock;
        this.categoria = categoria;
        this.tipoProducto = "generico";
    }
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getTipoProducto() { return tipoProducto; }
    public void setTipoProducto(String tipoProducto) { this.tipoProducto = tipoProducto; }
    
    public String mostrarInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(id)
          .append(" | Nombre: ").append(nombre)
          .append(" | Descripción: ").append(descripcion)
          .append(" | Precio: $").append(String.format("%.2f", precio))
          .append(" | Stock: ").append(stock)
          .append(" | Categoría: ").append(categoria != null ? categoria.getNombre() : "Sin categoría");
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return mostrarInfo();
    }
}