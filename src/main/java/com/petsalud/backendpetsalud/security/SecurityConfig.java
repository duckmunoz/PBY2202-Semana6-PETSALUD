package com.petsalud.backendpetsalud.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UsuarioDetailsService usuarioDetailsService;

    public SecurityConfig(UsuarioDetailsService usuarioDetailsService) {
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                // Registro publico
                .requestMatchers(HttpMethod.POST,
                    "/api/usuarios/registro").permitAll()

                // Usuarios
                .requestMatchers(HttpMethod.GET,
                    "/api/usuarios").hasAuthority("ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/usuarios/**").hasAuthority("ADMIN")

                .requestMatchers("/api/usuarios/**")
                    .authenticated()

                // Expedientes medicos
                .requestMatchers("/api/expedientes/**")
                    .hasAnyAuthority("VETERINARIO", "ADMIN")

                // Citas veterinarias
                .requestMatchers(HttpMethod.PUT,
                    "/api/citas/*/estado")
                    .hasAnyAuthority("VETERINARIO", "ADMIN")

                .requestMatchers(
                    "/api/citas/veterinario/**",
                    "/api/citas/entre-fechas")
                    .hasAnyAuthority("VETERINARIO", "ADMIN")

                .requestMatchers("/api/citas/**")
                    .hasAnyAuthority("CLIENTE", "VETERINARIO", "ADMIN")

                // Mascotas
                .requestMatchers("/api/mascotas/**")
                    .hasAnyAuthority("CLIENTE", "VETERINARIO", "ADMIN")

                // Productos
                .requestMatchers(HttpMethod.GET,
                    "/api/productos/**").authenticated()

                .requestMatchers("/api/productos/**")
                    .hasAuthority("ADMIN")

                // Ventas
                .requestMatchers(HttpMethod.GET,
                    "/api/ventas").hasAuthority("ADMIN")

                .requestMatchers(HttpMethod.POST,
                    "/api/ventas").hasAuthority("ADMIN")

                .requestMatchers("/api/ventas/**")
                    .hasAnyAuthority("CLIENTE", "ADMIN")

                // Notificaciones
                .requestMatchers(HttpMethod.POST,
                    "/api/notificaciones/**").hasAuthority("ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/notificaciones/**").hasAuthority("ADMIN")

                .requestMatchers("/api/notificaciones/**")
                    .authenticated()

                // Recompensas
                .requestMatchers(HttpMethod.POST,
                    "/api/recompensas/**").hasAuthority("ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/recompensas/**").hasAuthority("ADMIN")

                .requestMatchers("/api/recompensas/**")
                    .hasAnyAuthority("CLIENTE", "ADMIN")

                // Denegar rutas no contempladas
                .anyRequest().denyAll()
            )

            .userDetailsService(usuarioDetailsService)

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .httpBasic(withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
}