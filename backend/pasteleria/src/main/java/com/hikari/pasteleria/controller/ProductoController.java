package com.hikari.pasteleria.controller;

import com.hikari.pasteleria.models.Producto;
import com.hikari.pasteleria.repository.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductoController {

    private final ProductoRepository productoRepo;

    public ProductoController(ProductoRepository productoRepo) {
        this.productoRepo = productoRepo;
    }

    // 🔓 TODOS
    @GetMapping
    public List<Producto> listar() {
        return productoRepo.findAll();
    }

    // 🔓 TODOS
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return productoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔐 SOLO ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Producto> crear(@RequestBody Producto producto) {
        return ResponseEntity.ok(productoRepo.save(producto));
    }

    // 🔐 SOLO ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(
            @PathVariable Long id,
            @RequestBody Producto producto) {

        return productoRepo.findById(id)
                .map(p -> {
                    p.setName(producto.getName());
                    p.setDescription(producto.getDescription());
                    p.setPrice(producto.getPrice());
                    p.setStock(producto.getStock());
                    p.setImageUrl(producto.getImageUrl());
                    return ResponseEntity.ok(productoRepo.save(p));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔐 SOLO ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        return productoRepo.findById(id)
                .map(p -> {
                    productoRepo.delete(p);
                    return ResponseEntity.ok(Map.of("message", "Producto eliminado"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔐 SOLO ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/seed")
    public ResponseEntity<?> seedProducts() {

        if (productoRepo.count() > 0) {
            return ResponseEntity.ok(Map.of("message", "Ya existen productos"));
        }

        String[][] productos = {
            {"Torta Chocolate", "45000", "Torta de chocolate premium", "/img/50_4.jpg"},
            {"Torta Vainilla", "40000", "Torta clásica de vainilla", "/img/circular_vainilla_2.jpeg"}
        };

        for (String[] p : productos) {
            Producto prod = new Producto();
            prod.setName(p[0]);
            prod.setPrice(new BigDecimal(p[1]));
            prod.setDescription(p[2]);
            prod.setImageUrl(p[3]);
            prod.setStock(100);
            productoRepo.save(prod);
        }

        return ResponseEntity.ok(Map.of("message", "Productos creados"));
    }
}
