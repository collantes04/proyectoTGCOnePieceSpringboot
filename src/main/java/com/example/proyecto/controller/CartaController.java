package com.example.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.proyecto.models.Carta;
import com.example.proyecto.service.CartaService;
import com.example.proyecto.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping ("/api/")
public class CartaController {
    private final CartaService caServ;

    public CartaController(CartaService caServ){
        this.caServ = caServ;
    }

    @PostMapping ("/admin/crearcarta")
    public ResponseEntity<?> crearCarta(@RequestBody Carta carta) {
        return ResponseEntity.ok(caServ.crearCarta(carta));
    }

    @GetMapping("/cartas/{idCarta}")
    public ResponseEntity<?> listarCartas(@PathVariable String idCarta) {
        return ResponseEntity.ok(caServ.consultaCarta(idCarta));
    }
    
    @GetMapping("/cartas")
    public ResponseEntity<?> verCartas() {
        return ResponseEntity.ok(caServ.veCartas());
    }
    
    @GetMapping("/cartas/verporcolor")
    public ResponseEntity<?> verPorColor(@PathVariable String color) {
        return ResponseEntity.ok(caServ.porColor(color));
    }
    
    //Borrar una carta por su id
   @DeleteMapping("/admin/borrarCarta/{idCarta}")
    public ResponseEntity<?> eliminarCarta(@PathVariable String idCarta) {
        return ResponseEntity.ok(caServ.eliminarCarta(idCarta));
    }
    
}
