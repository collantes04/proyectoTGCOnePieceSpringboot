package com.example.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.proyecto.models.Coleccion;
import java.util.List;


public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    Coleccion findByNombreColeccion(String nombreColeccion);
}
