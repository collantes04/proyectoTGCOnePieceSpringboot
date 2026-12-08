package com.example.proyecto.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration 
@EnableWebSecurity 
public class SecurityConfig {
    private final JWTAuthFilter jwtAuthFilter;

    public SecurityConfig(JWTAuthFilter jwtAuthFilter){
        this.jwtAuthFilter = jwtAuthFilter;
    }


    //Filtro de endpoints por roles de usuario
    @Bean 
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth

            .requestMatchers("/api/auth/**").permitAll()
            //Solo ADMINS
            .requestMatchers("/api/admin/**").hasAuthority("admin")
            .requestMatchers("/api/view/**").hasAuthority("admin")

            //ADMINS Y USUARIOS
            .requestMatchers("/api/colecciones/**").hasAnyAuthority("admin", "user")
            .requestMatchers("/api/cartas/**").hasAnyAuthority("admin", "user")
            .requestMatchers("/api/sets/**").hasAnyAuthority("admin", "user")
            .requestMatchers("/api/auth/logout").hasAnyAuthority("admin", "user")

            // Cualquier usuario autenticado
            .anyRequest().authenticated()

        )
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();

    }

    //Codificador de contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
