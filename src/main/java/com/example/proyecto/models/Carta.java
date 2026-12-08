package com.example.proyecto.models;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table (name = "carta")
@Data 
public class Carta {
    @Id 
    @Column (name = "cartaId")
    private String cartaId;

    @Column (name = "nombreCarta")
    private String nombreCarta;

    @Column (name = "atributo")
    private String atributo; //rareza de la carta

    @Column (name = "color")
    private String color;

    @Column (name = "tipoCarta")
    private String tipoCarta;

    @Column (name = "subtipo")
    private String subtipo;

    @JoinColumn (name = "setId")
    @ManyToOne
    private Setc setId;

    @OneToMany(mappedBy = "cartaId")
    @JsonIgnore 
    private List<CartaColeccion> colecciones;
}
