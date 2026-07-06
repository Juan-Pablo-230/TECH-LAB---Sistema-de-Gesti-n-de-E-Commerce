package com.techlab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bebidas")
public class Bebida extends Producto {
    @Column(name = "volumen_litros")
    private Double volumenLitros;
    
    public Bebida() {}
    
    public Bebida(String nombre, String descripcion, Double precio, 
                 String imagenUrl, Integer stock, Categoria categoria, Double volumenLitros) {
        super(nombre, descripcion, precio, imagenUrl, stock, categoria);
        this.volumenLitros = volumenLitros;
        this.setTipoProducto("bebida");
    }
    
    public Double getVolumenLitros() { return volumenLitros; }
    public void setVolumenLitros(Double volumenLitros) { this.volumenLitros = volumenLitros; }
    
    @Override
    public String toString() {
        return super.toString() + " | Volumen: " + volumenLitros + "L";
    }
}