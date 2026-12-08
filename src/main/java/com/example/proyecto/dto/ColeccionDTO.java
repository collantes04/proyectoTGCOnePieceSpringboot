package com.example.proyecto.dto;

import java.util.List;

import com.example.proyecto.models.Carta;

public record ColeccionDTO(
    Long idUsuario,
    String nombreColeccion,
    List<Carta> cartas
) {
}
