package com.example.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.proyecto.models.Carta;

public interface CartaRepository extends JpaRepository<Carta, String> {
    List<Carta> findByColor(String color);
    boolean deleteByCartaId(String cartaId);
}
