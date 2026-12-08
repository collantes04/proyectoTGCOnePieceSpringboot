package com.example.proyecto.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data 
@Entity 
@Table (name = "usuario")
public class Usuario {

    @Id 
    @Column (name = "idUsuario")
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "nombre")
    @NotBlank (message = "No puede ir vacio")
    private String nombre;

    @Column (name = "email", unique = true)
    @Email //comprobador formato email
    private String email;

    @Column (name = "password")
    @Size (min = 8, max = 64, message = "La clave debe tener mas de 8 caracteres y menos de 64")
    @JsonProperty (access = JsonProperty.Access.WRITE_ONLY)
    private String password;


    //Los roles se gestionan desde la BBDD todos empiezan como "usuario"
    @Column(name = "roles")
    private String roles = "user";

    @OneToMany (mappedBy = "idUsuario")
    @JsonIgnore 
    @ToString.Exclude
    private List<Coleccion> colecciones;
}
