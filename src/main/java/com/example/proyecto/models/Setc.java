package com.example.proyecto.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table (name = "set")
@Data 
public class Setc {

    @Id 
    @Column (name = "setId")
    private String setId;

    @Column (name = "nombreSet", unique = true)
    private String nombreSet;

    @OneToMany (mappedBy = "setId", cascade = CascadeType.REMOVE)
    @JsonIgnore //Hay que ponerlo para evitar recursion y oculta este atributo
    private List<Carta> cartasSet;
}
