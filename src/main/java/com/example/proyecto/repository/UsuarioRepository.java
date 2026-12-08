package com.example.proyecto.repository;


import com.example.proyecto.models.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;



public interface UsuarioRepository extends JpaRepository<Usuario, Long>{

    Usuario findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPassword(String password);

}
