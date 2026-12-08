package com.example.proyecto.controller;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.proyecto.dto.AddCartaDTO;
import com.example.proyecto.dto.UsuarioCustomDetails;
import com.example.proyecto.service.ColeccionService;
import com.example.proyecto.service.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping ("/api/colecciones")
public class ColeccionController {
    private final ColeccionService colServ;

    public ColeccionController(ColeccionService colServ){
        this.colServ = colServ;
    }

    @PostMapping(value = "/crear/{nombre}")
    public ResponseEntity<?> crearColeccion(@PathVariable  String nombre, @AuthenticationPrincipal UsuarioCustomDetails usuario){
        return ResponseEntity.ok(colServ.crearColeccion(nombre, usuario.getUsername()));
    }

    @PostMapping("/addCarta")
    public ResponseEntity<?> addCarta(@RequestBody AddCartaDTO dto,
        @AuthenticationPrincipal UsuarioCustomDetails usuario) {
        
        return ResponseEntity.ok(colServ.addCarta(dto.nombreCol(), dto.cartaId(), usuario.getUsername()));//el username es el email es decir la PK
    }
    
    @GetMapping("/vercoleccion/{nombre}")
    public ResponseEntity<?> verColeccion(@PathVariable String nombre) {
        return ResponseEntity.ok(colServ.verColeccion(nombre));
    }
}
