package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.repository.*;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("acceso")
public class AccesoService {

    private final UsuarioRepository usuarioRepository;
    private final MascotaRepository mascotaRepository;
    private final CitaRepository citaRepository;
    private final VentaRepository ventaRepository;
    private final NotificacionRepository notificacionRepository;
    private final RecompensaRepository recompensaRepository;

    public AccesoService(
            UsuarioRepository usuarioRepository,
            MascotaRepository mascotaRepository,
            CitaRepository citaRepository,
            VentaRepository ventaRepository,
            NotificacionRepository notificacionRepository,
            RecompensaRepository recompensaRepository) {

        this.usuarioRepository = usuarioRepository;
        this.mascotaRepository = mascotaRepository;
        this.citaRepository = citaRepository;
        this.ventaRepository = ventaRepository;
        this.notificacionRepository = notificacionRepository;
        this.recompensaRepository = recompensaRepository;
    }

    public boolean esAdmin(Authentication auth) {
        return tieneRol(auth, "ADMIN");
    }

    public boolean esVeterinario(Authentication auth) {
        return tieneRol(auth, "VETERINARIO");
    }

    private boolean tieneRol(Authentication auth, String rol) {
        return auth != null && auth.isAuthenticated()
                && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(rol));
    }

    public boolean usuario(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        return usuarioRepository.findById(id)
                .map(u -> u.getEmail().equals(auth.getName()))
                .orElse(false);
    }

    public boolean mascota(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        return mascotaRepository.findById(id)
                .map(m -> m.getPropietario() != null
                        && usuario(m.getPropietario().getId(), auth))
                .orElse(false);
    }

    public boolean cita(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        return citaRepository.findById(id)
                .map(c -> {
                    if (esVeterinario(auth)) {
                        return c.getVeterinario() != null
                                && usuario(
                                    c.getVeterinario().getId(), auth);
                    }

                    return c.getMascota() != null
                            && mascota(c.getMascota().getId(), auth);
                })
                .orElse(false);
    }

    public boolean venta(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        return ventaRepository.findById(id)
                .map(v -> v.getUsuario() != null
                        && usuario(v.getUsuario().getId(), auth))
                .orElse(false);
    }

    public boolean notificacion(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        return notificacionRepository.findById(id)
                .map(n -> n.getUsuario() != null
                        && usuario(n.getUsuario().getId(), auth))
                .orElse(false);
    }

    public boolean recompensa(Long id, Authentication auth) {

        if (esAdmin(auth)) {
            return true;
        }

        return recompensaRepository.findById(id)
                .map(r -> r.getUsuario() != null
                        && usuario(r.getUsuario().getId(), auth))
                .orElse(false);
    }
}