package com.example.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.proyecto.dto.LoginResponse;
import com.example.proyecto.models.Usuario;
import com.example.proyecto.service.UsuarioService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping ("/api/")
public class UsuarioController {
    private final UsuarioService usServ;

    public UsuarioController(UsuarioService usServ){
        this.usServ = usServ;
    }


    @PostMapping("auth/registro")
    public ResponseEntity<?> registro(@RequestBody Usuario u) {
        try {
            String ret = "";
            if (usServ.registro(u)) {
                ret = "Usuario registrado correctamente";
            }
            return ResponseEntity.ok(ret);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
    

    @PostMapping("auth/login")
    public ResponseEntity<?> login(@RequestBody LoginResponse lg) {
        try {
            //CookieHttpOnly forma más segura de almacenar el JWT en una aplicación web cliente
            ResponseCookie cookie = usServ.login(lg);
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("Login correcto");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("auth/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = usServ.logout();

        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body("Logout correcto");

    }
}
