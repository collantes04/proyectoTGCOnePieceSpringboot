package com.example.proyecto.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.proyecto.dto.UsuarioCustomDetails;
import com.example.proyecto.service.CustomUserDetailsService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component 
public class JWTAuthFilter extends OncePerRequestFilter{
    
    private final JWTService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    public JWTAuthFilter(JWTService jwtService, CustomUserDetailsService customUserDetailsService) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String token = null;

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookie.getName().equals("authTok")) {
                    token = cookie.getValue();
                    break;
                }
            }
        }
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String email = jwtService.extractEmail(token);


            //Compruebo que el email se haya extraido y que no exista aun una autenticación
            if (email != null &&
                     SecurityContextHolder.getContext().getAuthentication() == null) {



                        //Cargo los datos del usuario desde la base de datos mediante su email
                        //El servicio devuelve un UserDetails que contiene los datos y autorizaciones del usuario
                        UsuarioCustomDetails userDetails =
                        (UsuarioCustomDetails) customUserDetailsService.loadUserByUsername(email);

                        //veo que el token sea valido, y me traigo el username
                if (jwtService.isTokenValid(token, userDetails.getUsername())) {


                    //Creo un una autenticacion con los datos del usuario con token valido 
                    //y la autorizacion obtenida de la base de datos
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );


                            //En la autenticacion añado los detalle y la request
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // Guardo la autenticación en el SecurityContext de Spring Security.
                    // A partir de aquí, Spring Security puede consultar las authorities
                    // del usuario para comprobar si tiene permiso para acceder al endpoint.
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

                /*La clase UsuarioCustomDetails sirve para traer tras comprobar el JWT es válido en el filtro JWT
                los roles del usuario que contiene el JWT y firmar las autorizaciones que tiene (admin o user)
                estipuladas en el SecurityConfig, los roles los trae de la base de datos*/
            }

        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

}
