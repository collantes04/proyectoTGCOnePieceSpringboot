package com.example.proyecto.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.proyecto.dto.ColeccionDTO;
import com.example.proyecto.models.Carta;
import com.example.proyecto.models.CartaColeccion;
import com.example.proyecto.models.Coleccion;
import com.example.proyecto.models.Usuario;
import com.example.proyecto.repository.CartaColeccionRepository;
import com.example.proyecto.repository.CartaRepository;
import com.example.proyecto.repository.ColeccionRepository;
import com.example.proyecto.repository.UsuarioRepository;

import io.jsonwebtoken.Jwt;

@Service 
public class ColeccionService {
    private final ColeccionRepository cRep;
    private final UsuarioRepository urep;
    private final CartaRepository cardRep;
    private final CartaColeccionRepository ccRep;

    public ColeccionService(ColeccionRepository cRep, UsuarioRepository urep, CartaRepository cardRep, CartaColeccionRepository ccRep){
        this.cRep = cRep;
        this.urep = urep;
        this.cardRep = cardRep;
        this.ccRep = ccRep;
    }

    public boolean crearColeccion(String nombre, String username){
        Coleccion col = new Coleccion();
        Usuario us = urep.findByEmail(username);

        if (us==null) {
            return false;
        }

        col.setIdUsuario(us);
        col.setNombreColeccion(nombre);

        cRep.save(col);
        return true;
    }

    public boolean addCarta(String nomCol, String idcarta, String email){
            Usuario us = urep.findByEmail(email);

            if (us == null) {
                return false;
            }

            Coleccion col = cRep.findByNombreColeccion(nomCol);


            if (col == null) {
                return false;
            }

            Carta car = cardRep.findById(idcarta).orElseThrow();

            if (car == null) {
                return false;
            }

            CartaColeccion cc = ccRep.findByCartaIdAndIdColeccion(car, col);

            if (cc != null) {
                cc.setCantidad(cc.getCantidad()+1);
            } else {
                cc = new CartaColeccion();
                cc.setIdColeccion(col);
                cc.setCartaId(car);
                cc.setCantidad(1L);
            }

            ccRep.save(cc);
            return true;
    }

    public ColeccionDTO verColeccion(String nombre){
        Coleccion col = cRep.findByNombreColeccion(nombre);
        List<Carta> cartas = new ArrayList<>();

        for (CartaColeccion cc : col.getColeccion()) {
            cartas.add(cc.getCartaId());
        }

        return new ColeccionDTO(col.getIdUsuario().getId(), col.getNombreColeccion(), cartas);
    }
}
