package com.techlab.utils;

public class Validador {
    public static boolean esNumero(String texto) {
        try {
            Double.parseDouble(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean esEntero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean esPrecioValido(double precio) {
        return precio > 0;
    }
    
    public static boolean esStockValido(int stock) {
        return stock >= 0;
    }
}