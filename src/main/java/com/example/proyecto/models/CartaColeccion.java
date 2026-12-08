package com.example.proyecto.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Table (name = "cartaColeccion")
@Entity 
@Data 
public class CartaColeccion {

    @Id 
    @Column (name = "idCC") //es puramente para serializar
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long idCC;

    @ManyToOne
    @JoinColumn(name = "idColeccion")
    private Coleccion idColeccion;

    @ManyToOne 
    @JoinColumn(name = "cartaId")
    private Carta cartaId;

    @Column (name = "cantidad")
    private Long cantidad; //para ver las repetidas
}
