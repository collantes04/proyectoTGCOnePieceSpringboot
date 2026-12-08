package com.example.proyecto.service;



import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.proyecto.dto.LoginResponse;
import com.example.proyecto.models.Usuario;
import com.example.proyecto.repository.UsuarioRepository;
import com.example.proyecto.security.JWTService;

@Service 
public class UsuarioService {
        
    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;
    private final JWTService jwtService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JWTService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    //Registro
    public boolean registro(Usuario usuario) throws RuntimeException{  

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El usuario con ese email ya existe");
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRoles("user");
        usuarioRepository.save(usuario);

        return true;
    }

    public ResponseCookie login(LoginResponse loginResponse) throws RuntimeException{
        Usuario usuario = usuarioRepository.findByEmail(loginResponse.email());

        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado");
        }

        if (!passwordEncoder.matches(loginResponse.password(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        } 


        //Creo una cookie httponly para guardar dentro el JWT
        ResponseCookie cookie = ResponseCookie.from("authTok", jwtService.generateToken(loginResponse.email(), usuario.getRoles()))
        .httpOnly(true)
        .secure(true)
        .sameSite("Strict")
        .path("/")
        .maxAge(86400)
        .build();

        return cookie;

    }

    public ResponseCookie logout(){  
        return ResponseCookie.from("authTok", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

    }
}

