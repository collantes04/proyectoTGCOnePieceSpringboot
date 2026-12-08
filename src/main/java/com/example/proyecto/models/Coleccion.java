package com.example.proyecto.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

@Table (name = "coleccion")
@Entity 
@Data 
public class Coleccion {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY) //id autogenerada a cada coleccion de usuario
    @Column (name = "idColeccion")
    private Long idColeccion;

    @Column (name = "nombreColeccion")
    private String nombreColeccion;

    //Usuario al que le pertenece una coleccion
    @ManyToOne
    @JoinColumn  (name = "idUsuario")
    private Usuario idUsuario;


    @OneToMany (mappedBy = "idColeccion", cascade = CascadeType.REMOVE)
    @JsonIgnore 
    @ToString.Exclude
    private List<CartaColeccion> coleccion;

}
