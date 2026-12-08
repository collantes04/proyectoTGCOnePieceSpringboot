package com.example.proyecto.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.proyecto.models.Carta;
import com.example.proyecto.repository.CartaRepository;
import com.example.proyecto.repository.SetRepository;


@Service 
public class CartaService {
    private final CartaRepository cRep;

    public CartaService(CartaRepository cRep){
        this.cRep = cRep;
    }


    public String crearCarta(Carta carta){
        cRep.save(carta);
        return "Carta creada con exito";
    }

    public Carta consultaCarta(String idCarta){
        return cRep.findById(idCarta).orElseThrow();
    }

    public List<Carta> veCartas(){
        return cRep.findAll();
    }

    public List<Carta> porColor(String color){
        return cRep.findByColor(color);
    }

    public boolean eliminarCarta(String idCarta){
        return cRep.deleteByCartaId(idCarta);
    }
}
