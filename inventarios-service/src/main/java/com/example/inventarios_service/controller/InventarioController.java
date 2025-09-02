package com.example.inventarios_service.controller;

import com.example.inventarios_service.model.Inventario;
import com.example.inventarios_service.service.InventarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    // Crear / setear inventario (útil para pruebas)
    @PostMapping
    public ResponseEntity<Inventario> crearInventario(@RequestBody Inventario inv) {
        Inventario saved = inventarioService.actualizarInventario(inv.getProductoId(), inv.getCantidad());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Consultar inventario + info producto
    @GetMapping("/{productoId}")
    public ResponseEntity<?> obtenerInventario(@PathVariable Long productoId) {
        Optional<Inventario> invOpt = inventarioService.obtenerInventario(productoId);
        if (invOpt.isEmpty()) return ResponseEntity.notFound().build();

        Map<String, Object> producto = inventarioService.obtenerProductoPorId(productoId);
        Map<String, Object> resp = new HashMap<>();
        resp.put("producto", producto);       // puede ser null si productos no lo encuentra
        resp.put("inventario", invOpt.get().getCantidad());
        return ResponseEntity.ok(resp);
    }

    // Actualizar inventario tras compra
    @PutMapping("/{productoId}/comprar/{cantidad}")
    public ResponseEntity<?> comprar(@PathVariable Long productoId, @PathVariable int cantidad) {
        try {
            Inventario actualizado = inventarioService.actualizarInventario(productoId, cantidad);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
