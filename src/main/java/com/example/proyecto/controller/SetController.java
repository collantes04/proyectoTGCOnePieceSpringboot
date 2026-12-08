package com.example.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.proyecto.models.Setc;
import com.example.proyecto.service.SetService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping("/api/")
public class SetController {
    private final SetService setServ;

    public SetController(SetService setServ){
        this.setServ = setServ;
    }

    //Solo los admin pueden crear un set y está protegido en el SecurityConfig
    @PostMapping("/admin/crearset")
    public ResponseEntity<?> postMethodName(@RequestBody Setc set) {
        return ResponseEntity.ok(setServ.crearSet(set));
    }
    
    //Obtiene los sets disponibles
    @GetMapping("/sets")
    public ResponseEntity<?> getSets() {
        return ResponseEntity.ok(setServ.getSet());
    }

    //Obtiene las cartas de cada set
    @GetMapping("/set/getcartaset/{setId}")
    public ResponseEntity<?> getCardSet(@PathVariable String setId) {
        return ResponseEntity.ok(setServ.getCardSet(setId));
    }
    
    //Borrar una carta por su id
   @DeleteMapping("/admin/borrarSet/{idSet}")
    public ResponseEntity<?> eliminarSet(@PathVariable String idSet) {
        return ResponseEntity.ok(setServ.borrarSet(idSet));
    }
}
