
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteService;

    private Mascota mascota;
    private Usuario veterinario;
    private ExpedienteMedico registro;

    @BeforeEach
    void setUp() {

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

        registro = ExpedienteMedico.builder()
                .id(1L)
                .descripcion("Consulta veterinaria")
                .diagnostico("Dermatitis")
                .tratamiento("Tratamiento dermatologico")
                .mascota(mascota)
                .veterinario(veterinario)
                .build();
    }

    @Test
    void debeAgregarRegistroCorrectamente() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        when(expedienteMedicoRepository.save(
                any(ExpedienteMedico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExpedienteMedico resultado =
                expedienteService.agregarRegistro(
                        1L, 2L, registro);

        assertNotNull(resultado);
        assertNull(resultado.getId());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        assertEquals("Dermatitis", resultado.getDiagnostico());
        assertNotNull(resultado.getFecha());

        verify(expedienteMedicoRepository).save(registro);
    }

    @Test
    void debeRechazarRegistroNulo() {

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, null));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarDescripcionNula() {

        registro.setDescripcion(null);

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarDescripcionVacia() {

        registro.setDescripcion(" ");

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarDiagnosticoNulo() {

        registro.setDiagnostico(null);

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarDiagnosticoVacio() {

        registro.setDiagnostico("");

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarTratamientoNulo() {

        registro.setTratamiento(null);

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarTratamientoVacio() {

        registro.setTratamiento("");

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void debeRechazarMascotaInexistente() {

        when(mascotaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        99L, 2L, registro));

        verify(expedienteMedicoRepository, never())
                .save(any());
    }

    @Test
    void debeRechazarVeterinarioInexistente() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 99L, registro));

        verify(expedienteMedicoRepository, never())
                .save(any());
    }

    @Test
    void debeRechazarUsuarioSinRolVeterinario() {

        veterinario.setRol(Rol.CLIENTE);

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(veterinario));

        assertThrows(IllegalArgumentException.class, () ->
                expedienteService.agregarRegistro(
                        1L, 2L, registro));

        verify(expedienteMedicoRepository, never())
                .save(any());
    }

    @Test
    void debeObtenerRegistroPorId() {

        when(expedienteMedicoRepository.findById(1L))
                .thenReturn(Optional.of(registro));

        Optional<ExpedienteMedico> resultado =
                expedienteService.obtenerRegistroPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(registro, resultado.get());
    }

    @Test
    void debeRetornarVacioSiRegistroNoExiste() {

        when(expedienteMedicoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(
                expedienteService
                        .obtenerRegistroPorId(99L)
                        .isEmpty());
    }

    @Test
    void debeListarRegistrosPorMascota() {

        when(expedienteMedicoRepository.findByMascotaId(1L))
                .thenReturn(List.of(registro));

        List<ExpedienteMedico> resultado =
                expedienteService.listarRegistrosPorMascota(1L);

        assertEquals(1, resultado.size());
        assertEquals(registro, resultado.get(0));
    }

    @Test
    void debeRetornarListaVaciaSinRegistros() {

        when(expedienteMedicoRepository.findByMascotaId(1L))
                .thenReturn(List.of());

        assertTrue(
                expedienteService
                        .listarRegistrosPorMascota(1L)
                        .isEmpty());
    }

    @Test
    void debeEliminarRegistro() {

        expedienteService.eliminarRegistro(1L);

        verify(expedienteMedicoRepository).deleteById(1L);
    }
}
