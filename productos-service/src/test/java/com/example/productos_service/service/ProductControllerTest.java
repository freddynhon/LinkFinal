package com.example.productos_service.service;

import com.example.productos_service.controller.ProductController;
import com.example.productos_service.model.Product;
import com.example.productos_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearProducto_ok() {
        Product producto = new Product("Laptop", 2500.0);
        Product guardado = new Product("Laptop", 2500.0);

        when(productRepository.save(any(Product.class))).thenReturn(guardado);

        Product response = productController.createProduct(producto);

        assertNotNull(response);
    }

    @Test
    void actualizarProducto_ok() {
        Product existente = new Product("Laptop", 2500.0);
        Product actualizado = new Product("Laptop Gamer", 3200.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productRepository.save(any(Product.class))).thenReturn(actualizado);

        ResponseEntity<Product> response = productController.updateProduct(1L, actualizado);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Laptop Gamer", response.getBody().getNombre());
    }

    @Test
    void actualizarProducto_noExiste() {
        Product actualizado = new Product("Laptop Gamer", 3200.0);

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Product> response = productController.updateProduct(1L, actualizado);

        assertEquals(404, response.getStatusCodeValue());
    }
}
