package com.example.inventarios_service.repository;

import com.example.inventarios_service.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventarioRepository extends JpaRepository<Inventario, Long> { }
