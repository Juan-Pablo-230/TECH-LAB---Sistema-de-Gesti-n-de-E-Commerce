package com.techlab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "comidas")
public class Comida extends Producto {
    @Column(name = "fecha_vencimiento")
    private String fechaVencimiento;
    
    public Comida() {}
    
    public Comida(String nombre, String descripcion, Double precio, 
                 String imagenUrl, Integer stock, Categoria categoria, String fechaVencimiento) {
        super(nombre, descripcion, precio, imagenUrl, stock, categoria);
        this.fechaVencimiento = fechaVencimiento;
        this.setTipoProducto("comida");
    }
    
    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    
    @Override
    public String toString() {
        return super.toString() + " | Vence: " + fechaVencimiento;
    }
}