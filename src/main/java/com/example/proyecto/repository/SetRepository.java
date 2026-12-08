package com.example.proyecto.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.proyecto.models.Setc;
import java.util.List;
import java.util.Optional;


public interface SetRepository extends JpaRepository<Setc, String>{
    List<Setc> getByNombreSet(String nombreSet);
    Optional<Setc> getBySetId(String setId); 

    boolean deleteBySetId(String setId);
}
