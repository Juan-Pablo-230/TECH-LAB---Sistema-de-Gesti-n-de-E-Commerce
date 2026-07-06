package com.techlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.techlab")
public class Main {
    
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
        System.out.println("================================================");
        System.out.println("✅ TECH LAB con Spring Boot iniciado");
        System.out.println("   🌐 http://localhost:8080");
        System.out.println("================================================");
    }
}