package com.example.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.proyecto.models.Carta;
import com.example.proyecto.models.CartaColeccion;
import com.example.proyecto.models.Coleccion;

public interface CartaColeccionRepository extends JpaRepository<CartaColeccion, Long>{
    boolean existsByCartaIdAndIdColeccion(Carta carta, Coleccion coleccion);
    CartaColeccion findByCartaIdAndIdColeccion(Carta carta, Coleccion coleccion);
}
