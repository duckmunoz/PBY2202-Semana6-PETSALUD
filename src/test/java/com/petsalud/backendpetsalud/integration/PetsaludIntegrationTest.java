
package com.petsalud.backendpetsalud.integration;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.service.*;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PetsaludIntegrationTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private CitaService citaService;

    @Autowired
    private ExpedienteMedicoService expedienteService;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ExpedienteMedicoRepository expedienteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Usuario cliente;
    private Usuario veterinario;
    private Mascota mascota;
    private Producto producto;

    @BeforeEach
    void setUp() {

        cliente = usuarioService.registrarUsuario(
                Usuario.builder()
                        .email("cliente@integration.cl")
                        .password("Prueba1234")
                        .nombre("Cliente Integracion")
                        .rol(Rol.CLIENTE)
                        .build());

        veterinario = usuarioRepository.save(
                Usuario.builder()
                        .email("vet@integration.cl")
                        .password(passwordEncoder.encode("Prueba1234"))
                        .nombre("Veterinario Integracion")
                        .rol(Rol.VETERINARIO)
                        .build());

        mascota = mascotaService.registrarMascota(
                Mascota.builder()
                        .nombre("Luna")
                        .especie("Perro")
                        .raza("Labrador")
                        .build(),
                cliente.getId());

        producto = productoRepository.save(
                Producto.builder()
                        .nombre("Alimento")
                        .precio(new BigDecimal("15000"))
                        .stock(10)
                        .categoria("Alimentos")
                        .build());
    }

    @Test
    void debePersistirUsuarioConPasswordProtegida() {

        entityManager.flush();
        entityManager.clear();

        Usuario resultado = usuarioRepository
                .findById(cliente.getId())
                .orElseThrow();

        assertEquals(Rol.CLIENTE, resultado.getRol());

        assertNotEquals(
                "Prueba1234", resultado.getPassword());

        assertTrue(passwordEncoder.matches(
                "Prueba1234", resultado.getPassword()));
    }

    @Test
    void debePersistirMascotaConPropietarioCorrecto() {

        entityManager.flush();
        entityManager.clear();

        Mascota resultado = mascotaRepository
                .findById(mascota.getId())
                .orElseThrow();

        assertEquals("Luna", resultado.getNombre());

        assertEquals(
                cliente.getId(),
                resultado.getPropietario().getId());

        assertEquals(1, mascotaRepository
                .findByPropietarioId(cliente.getId()).size());
    }

    @Test
    void debePersistirCitaConRelacionesCorrectas() {

        Cita cita = citaService.agendarCita(
                mascota.getId(),
                veterinario.getId(),
                LocalDateTime.now().plusDays(2),
                "Control general");

        entityManager.flush();
        entityManager.clear();

        Cita resultado = citaRepository
                .findById(cita.getId())
                .orElseThrow();

        assertEquals("Agendada", resultado.getEstado());

        assertEquals(
                mascota.getId(),
                resultado.getMascota().getId());

        assertEquals(
                veterinario.getId(),
                resultado.getVeterinario().getId());
    }

    @Test
    void debePersistirCancelacionSinEliminarCita() {

        Cita cita = citaService.agendarCita(
                mascota.getId(),
                veterinario.getId(),
                LocalDateTime.now().plusDays(3),
                "Control general");

        citaService.cancelarCita(cita.getId());

        entityManager.flush();
        entityManager.clear();

        Cita resultado = citaRepository
                .findById(cita.getId())
                .orElseThrow();

        assertEquals("Cancelada", resultado.getEstado());
    }

    @Test
    void debePersistirExpedienteMedico() {

        ExpedienteMedico registro =
                expedienteService.agregarRegistro(
                        mascota.getId(),
                        veterinario.getId(),
                        ExpedienteMedico.builder()
                                .descripcion("Consulta general")
                                .diagnostico("Paciente saludable")
                                .tratamiento("Control preventivo")
                                .build());

        entityManager.flush();
        entityManager.clear();

        ExpedienteMedico resultado = expedienteRepository
                .findById(registro.getId())
                .orElseThrow();

        assertEquals(
                "Paciente saludable",
                resultado.getDiagnostico());

        assertEquals(
                mascota.getId(),
                resultado.getMascota().getId());

        assertEquals(
                veterinario.getId(),
                resultado.getVeterinario().getId());

        assertNotNull(resultado.getFecha());
    }

    @Test
    void debePersistirVentaYDescontarStock() {

        Venta venta = ventaService.realizarVenta(
                cliente.getId(),
                List.of(producto.getId()));

        entityManager.flush();
        entityManager.clear();

        Producto actualizado = productoRepository
                .findById(producto.getId())
                .orElseThrow();

        Venta resultado = ventaRepository
                .findById(venta.getId())
                .orElseThrow();

        assertEquals(9, actualizado.getStock());

        assertEquals(0, new BigDecimal("15000")
                .compareTo(resultado.getTotal()));

        assertEquals(
                cliente.getId(),
                resultado.getUsuario().getId());

        assertEquals(1, resultado.getProductos().size());
    }

    @Test
    void debeDetectarHorarioVeterinarioOcupado() {

        LocalDateTime fecha =
                LocalDateTime.now().plusDays(4)
                        .withNano(0);

        citaService.agendarCita(
                mascota.getId(),
                veterinario.getId(),
                fecha,
                "Primera consulta");

        entityManager.flush();

        IllegalArgumentException error =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> citaService.agendarCita(
                                mascota.getId(),
                                veterinario.getId(),
                                fecha,
                                "Segunda consulta"));

        assertEquals(
                "El veterinario no tiene disponibilidad",
                error.getMessage());
    }
}
