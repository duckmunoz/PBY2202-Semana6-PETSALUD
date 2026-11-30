
package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccesoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private RecompensaRepository recompensaRepository;

    @InjectMocks
    private AccesoService accesoService;

    private Authentication clienteAuth;
    private Authentication otroClienteAuth;
    private Authentication veterinarioAuth;
    private Authentication adminAuth;

    private Usuario cliente;
    private Usuario veterinario;
    private Mascota mascota;
    private Cita cita;
    private Venta venta;
    private Notificacion notificacion;
    private Recompensa recompensa;

    private Authentication crearAuth(
            String email, String rol) {

        return new UsernamePasswordAuthenticationToken(
                email,
                null,
                List.of(new SimpleGrantedAuthority(rol)));
    }

    @BeforeEach
    void setUp() {

        clienteAuth = crearAuth(
                "cliente@petsalud.cl", "CLIENTE");

        otroClienteAuth = crearAuth(
                "otro@petsalud.cl", "CLIENTE");

        veterinarioAuth = crearAuth(
                "vet@petsalud.cl", "VETERINARIO");

        adminAuth = crearAuth(
                "admin@petsalud.cl", "ADMIN");

        cliente = Usuario.builder()
                .id(1L)
                .email("cliente@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        veterinario = Usuario.builder()
                .id(2L)
                .email("vet@petsalud.cl")
                .rol(Rol.VETERINARIO)
                .build();

        mascota = Mascota.builder()
                .id(10L)
                .nombre("Luna")
                .propietario(cliente)
                .build();

        cita = Cita.builder()
                .id(20L)
                .mascota(mascota)
                .veterinario(veterinario)
                .estado("Agendada")
                .build();

        venta = Venta.builder()
                .id(30L)
                .usuario(cliente)
                .build();

        notificacion = Notificacion.builder()
                .id(40L)
                .usuario(cliente)
                .build();

        recompensa = Recompensa.builder()
                .id(50L)
                .usuario(cliente)
                .build();
    }

    @Test
    void debeReconocerAdministrador() {

        assertTrue(accesoService.esAdmin(adminAuth));
        assertFalse(accesoService.esAdmin(clienteAuth));
        assertFalse(accesoService.esAdmin(null));
    }

    @Test
    void debeReconocerVeterinario() {

        assertTrue(
                accesoService.esVeterinario(veterinarioAuth));

        assertFalse(
                accesoService.esVeterinario(clienteAuth));

        assertFalse(
                accesoService.esVeterinario(adminAuth));
    }

    @Test
    void debePermitirAccesoAlUsuarioPropio() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.usuario(1L, clienteAuth));
    }

    @Test
    void debeDenegarAccesoAUsuarioAjeno() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.usuario(1L, otroClienteAuth));
    }

    @Test
    void debeDenegarUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertFalse(
                accesoService.usuario(99L, clienteAuth));
    }

    @Test
    void debeDenegarUsuarioSinAutenticacion() {

        assertFalse(accesoService.usuario(1L, null));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debeDenegarUsuarioNoAutenticado() {

        Authentication auth =
                new UsernamePasswordAuthenticationToken(
                        "cliente@petsalud.cl", null);

        assertFalse(accesoService.usuario(1L, auth));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void administradorDebeTenerAccesoGeneral() {

        assertTrue(accesoService.usuario(1L, adminAuth));
        assertTrue(accesoService.mascota(10L, adminAuth));
        assertTrue(accesoService.cita(20L, adminAuth));
        assertTrue(accesoService.venta(30L, adminAuth));

        assertTrue(
                accesoService.notificacion(40L, adminAuth));

        assertTrue(
                accesoService.recompensa(50L, adminAuth));

        verifyNoInteractions(
                usuarioRepository,
                mascotaRepository,
                citaRepository,
                ventaRepository,
                notificacionRepository,
                recompensaRepository);
    }

    @Test
    void debePermitirAccesoAMascotaPropia() {

        when(mascotaRepository.findById(10L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.mascota(10L, clienteAuth));
    }

    @Test
    void debeDenegarAccesoAMascotaAjena() {

        when(mascotaRepository.findById(10L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.mascota(10L, otroClienteAuth));
    }

    @Test
    void debeDenegarMascotaInexistente() {

        when(mascotaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertFalse(
                accesoService.mascota(99L, clienteAuth));
    }

    @Test
    void debeDenegarMascotaSinPropietario() {

        mascota.setPropietario(null);

        when(mascotaRepository.findById(10L))
                .thenReturn(Optional.of(mascota));

        assertFalse(
                accesoService.mascota(10L, clienteAuth));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debePermitirAccesoACitaPropia() {

        when(citaRepository.findById(20L))
                .thenReturn(Optional.of(cita));

        when(mascotaRepository.findById(10L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.cita(20L, clienteAuth));
    }

    @Test
    void debeDenegarAccesoACitaAjena() {

        when(citaRepository.findById(20L))
                .thenReturn(Optional.of(cita));

        when(mascotaRepository.findById(10L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.cita(20L, otroClienteAuth));
    }

    @Test
    void debePermitirCitaAlVeterinarioAsignado() {

        when(citaRepository.findById(20L))
                .thenReturn(Optional.of(cita));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        assertTrue(
                accesoService.cita(20L, veterinarioAuth));
    }

    @Test
    void debeDenegarCitaAVeterinarioNoAsignado() {

        Authentication otroVet = crearAuth(
                "otrovet@petsalud.cl", "VETERINARIO");

        when(citaRepository.findById(20L))
                .thenReturn(Optional.of(cita));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        assertFalse(accesoService.cita(20L, otroVet));
    }

    @Test
    void debeDenegarCitaInexistente() {

        when(citaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertFalse(
                accesoService.cita(99L, clienteAuth));
    }

    @Test
    void debePermitirAccesoAVentaPropia() {

        when(ventaRepository.findById(30L))
                .thenReturn(Optional.of(venta));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.venta(30L, clienteAuth));
    }

    @Test
    void debeDenegarAccesoAVentaAjena() {

        when(ventaRepository.findById(30L))
                .thenReturn(Optional.of(venta));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.venta(30L, otroClienteAuth));
    }

    @Test
    void debePermitirNotificacionPropia() {

        when(notificacionRepository.findById(40L))
                .thenReturn(Optional.of(notificacion));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.notificacion(40L, clienteAuth));
    }

    @Test
    void debeDenegarNotificacionAjena() {

        when(notificacionRepository.findById(40L))
                .thenReturn(Optional.of(notificacion));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.notificacion(
                        40L, otroClienteAuth));
    }

    @Test
    void debePermitirRecompensaPropia() {

        when(recompensaRepository.findById(50L))
                .thenReturn(Optional.of(recompensa));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertTrue(
                accesoService.recompensa(50L, clienteAuth));
    }

    @Test
    void debeDenegarRecompensaAjena() {

        when(recompensaRepository.findById(50L))
                .thenReturn(Optional.of(recompensa));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        assertFalse(
                accesoService.recompensa(
                        50L, otroClienteAuth));
    }
}
