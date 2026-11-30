
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascota;
    private Usuario veterinario;
    private Cita cita;
    private LocalDateTime fechaFutura;

    @BeforeEach
    void setUp() {

        fechaFutura = LocalDateTime.now().plusDays(2);

        mascota = Mascota.builder()
                .id(1L)
                .nombre("Luna")
                .especie("Perro")
                .build();

        veterinario = Usuario.builder()
                .id(2L)
                .nombre("Veterinario Prueba")
                .rol(Rol.VETERINARIO)
                .build();

        cita = Cita.builder()
                .id(1L)
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaFutura)
                .motivo("Control general")
                .estado("Agendada")
                .build();
    }

    @Test
    void debeAgendarCitaCorrectamente() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        when(citaRepository
                .existsByVeterinarioIdAndFechaHoraAndEstadoNot(
                        2L, fechaFutura, "Cancelada"))
                .thenReturn(false);

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cita resultado = citaService.agendarCita(
                1L, 2L, fechaFutura, "Control general");

        assertNotNull(resultado);
        assertEquals("Agendada", resultado.getEstado());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        assertEquals(fechaFutura, resultado.getFechaHora());

        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void debeRechazarFechaPasada() {

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L,
                        LocalDateTime.now().minusDays(1),
                        "Control general"));

        verifyNoInteractions(citaRepository);
    }

    @Test
    void debeRechazarFechaNula() {

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, null, "Control general"));

        verifyNoInteractions(citaRepository);
    }

    @Test
    void debeRechazarMotivoVacio() {

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, fechaFutura, ""));

        verifyNoInteractions(citaRepository);
    }

    @Test
    void debeRechazarMascotaInexistente() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, fechaFutura, "Control"));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void debeRechazarVeterinarioInexistente() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, fechaFutura, "Control"));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void debeRechazarUsuarioSinRolVeterinario() {

        veterinario.setRol(Rol.CLIENTE);

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, fechaFutura, "Control"));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void debeRechazarHorarioOcupado() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        when(citaRepository
                .existsByVeterinarioIdAndFechaHoraAndEstadoNot(
                        2L, fechaFutura, "Cancelada"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                citaService.agendarCita(
                        1L, 2L, fechaFutura, "Control"));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void debeObtenerCitaPorId() {

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        Optional<Cita> resultado =
                citaService.obtenerCitaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(cita, resultado.get());
    }

    @Test
    void debeActualizarEstadoCorrectamente() {

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cita resultado =
                citaService.actualizarEstadoCita(1L, "Completada");

        assertEquals("Completada", resultado.getEstado());

        verify(citaRepository).save(cita);
    }

    @Test
    void debeRechazarEstadoInvalido() {

        assertThrows(IllegalArgumentException.class, () ->
                citaService.actualizarEstadoCita(1L, "Desconocido"));

        verifyNoInteractions(citaRepository);
    }

    @Test
    void debeRechazarModificacionDeCitaFinalizada() {

        cita.setEstado("Completada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        assertThrows(IllegalArgumentException.class, () ->
                citaService.actualizarEstadoCita(1L, "Cancelada"));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void debeCancelarCitaSinEliminarRegistro() {

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenReturn(cita);

        citaService.cancelarCita(1L);

        assertEquals("Cancelada", cita.getEstado());

        verify(citaRepository).save(cita);
        verify(citaRepository, never()).deleteById(anyLong());
    }

    @Test
    void debeListarCitasPorMascota() {

        when(citaRepository.findByMascotaId(1L))
                .thenReturn(List.of(cita));

        List<Cita> resultado =
                citaService.listarCitasPorMascota(1L);

        assertEquals(1, resultado.size());
        assertEquals(cita, resultado.get(0));
    }

    @Test
    void debeListarCitasPorVeterinario() {

        when(citaRepository.findByVeterinarioId(2L))
                .thenReturn(List.of(cita));

        List<Cita> resultado =
                citaService.listarCitasPorVeterinario(2L);

        assertEquals(1, resultado.size());
        assertEquals(cita, resultado.get(0));
    }

    @Test
    void debeListarCitasEntreFechas() {

        LocalDateTime inicio = fechaFutura.minusDays(1);
        LocalDateTime fin = fechaFutura.plusDays(1);

        when(citaRepository.findByFechaHoraBetween(inicio, fin))
                .thenReturn(List.of(cita));

        List<Cita> resultado =
                citaService.listarCitasEntreFechas(inicio, fin);

        assertEquals(1, resultado.size());
    }

    @Test
    void debeRechazarRangoDeFechasInvalido() {

        assertThrows(IllegalArgumentException.class, () ->
                citaService.listarCitasEntreFechas(
                        fechaFutura.plusDays(1),
                        fechaFutura));

        verifyNoInteractions(citaRepository);
    }
}
