package com.example.inventarios_service.service;

import com.example.inventarios_service.model.Inventario;
import com.example.inventarios_service.repository.InventarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

@Service
public class InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private RestTemplate restTemplate;

    // 🔑 API Key compartida
    private static final String API_KEY = "SECRET_TEST";

    // URL del microservicio de productos
    private static final String PRODUCTOS_URL = "http://localhost:8083/productos/";

    public Inventario crearInventario(Inventario inventario) {
        return inventarioRepository.save(inventario);
    }

    public Optional<Inventario> obtenerInventario(Long productoId) {
        // Llamada al microservicio de productos con API Key
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", API_KEY);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    PRODUCTOS_URL + productoId,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return inventarioRepository.findById(productoId);
            } else {
                System.out.println("❌ Error al consultar producto: " + response.getStatusCode());
                return Optional.empty();
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error al conectar con productos-service: " + e.getMessage());
            return Optional.empty();
        }
    }

    public Inventario actualizarInventario(Long productoId, int cantidadComprada) {
        Optional<Inventario> inventarioOpt = inventarioRepository.findById(productoId);

        if (inventarioOpt.isPresent()) {
            Inventario inventario = inventarioOpt.get();
            inventario.setCantidad(inventario.getCantidad() - cantidadComprada);
            Inventario actualizado = inventarioRepository.save(inventario);

            // Emitir evento simple
            System.out.println("📢 Inventario actualizado: Producto " + productoId + 
                               " -> Nueva cantidad: " + actualizado.getCantidad());

            return actualizado;
        } else {
            throw new RuntimeException("No existe inventario para el producto con ID: " + productoId);
        }
    }

    public Map<String, Object> obtenerProductoPorId(Long productoId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'obtenerProductoPorId'");
    }
}
