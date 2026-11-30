
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Mascota mascota;
    private Usuario propietario;

    @BeforeEach
    void setUp() {

        propietario = Usuario.builder()
                .id(1L)
                .nombre("Cliente Prueba")
                .email("cliente@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();

        mascota = Mascota.builder()
                .id(1L)
                .nombre("Luna")
                .especie("Perro")
                .raza("Labrador")
                .fechaNacimiento(LocalDate.now().minusYears(2))
                .propietario(propietario)
                .build();
    }

    @Test
    void debeRegistrarMascotaCorrectamente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(propietario));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mascota resultado =
                mascotaService.registrarMascota(mascota, 1L);

        assertNotNull(resultado);
        assertEquals("Luna", resultado.getNombre());
        assertEquals(propietario, resultado.getPropietario());
        assertNull(resultado.getId());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void debeRechazarMascotaNula() {

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(null, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarNombreNulo() {

        mascota.setNombre(null);

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarNombreVacio() {

        mascota.setNombre(" ");

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarEspecieNula() {

        mascota.setEspecie(null);

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarEspecieVacia() {

        mascota.setEspecie("");

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarFechaNacimientoFutura() {

        mascota.setFechaNacimiento(
                LocalDate.now().plusDays(1));

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void debeRechazarPropietarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 99L));

        verify(mascotaRepository, never()).save(any());
    }

    @Test
    void debeRechazarPropietarioSinRolCliente() {

        propietario.setRol(Rol.VETERINARIO);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(propietario));

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.registrarMascota(mascota, 1L));

        verify(mascotaRepository, never()).save(any());
    }

    @Test
    void debeObtenerMascotaPorId() {

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        Optional<Mascota> resultado =
                mascotaService.obtenerMascotaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Luna", resultado.get().getNombre());
    }

    @Test
    void debeRetornarVacioSiMascotaNoExiste() {

        when(mascotaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(
                mascotaService.obtenerMascotaPorId(99L).isEmpty());
    }

    @Test
    void debeActualizarMascotaCorrectamente() {

        Mascota datosActualizados = Mascota.builder()
                .nombre("Luna Actualizada")
                .especie("Perro")
                .raza("Golden Retriever")
                .fechaNacimiento(LocalDate.now().minusYears(2))
                .build();

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mascota resultado =
                mascotaService.actualizarMascota(
                        1L, datosActualizados);

        assertEquals("Luna Actualizada", resultado.getNombre());
        assertEquals("Golden Retriever", resultado.getRaza());
        assertEquals(propietario, resultado.getPropietario());
        assertEquals(1L, resultado.getId());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void debeRechazarActualizacionDeMascotaInexistente() {

        when(mascotaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                mascotaService.actualizarMascota(99L, mascota));

        verify(mascotaRepository, never()).save(any());
    }

    @Test
    void debeEliminarMascota() {

        mascotaService.eliminarMascota(1L);

        verify(mascotaRepository).deleteById(1L);
    }

    @Test
    void debeListarMascotasPorPropietario() {

        when(mascotaRepository.findByPropietarioId(1L))
                .thenReturn(List.of(mascota));

        List<Mascota> resultado =
                mascotaService.listarMascotasPorPropietario(1L);

        assertEquals(1, resultado.size());
        assertEquals(mascota, resultado.get(0));
    }

    @Test
    void debeRetornarListaVaciaSiNoTieneMascotas() {

        when(mascotaRepository.findByPropietarioId(1L))
                .thenReturn(List.of());

        List<Mascota> resultado =
                mascotaService.listarMascotasPorPropietario(1L);

        assertTrue(resultado.isEmpty());
    }
}
