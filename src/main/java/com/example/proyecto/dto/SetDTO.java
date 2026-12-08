package com.example.proyecto.dto;

import java.util.List;

import com.example.proyecto.models.Carta;

public record SetDTO(
    String setId,
    String nombreSet,
    List<Carta> cartasSet
) {}