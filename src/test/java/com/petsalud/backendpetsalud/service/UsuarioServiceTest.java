
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Spy
    private PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {

        usuario = Usuario.builder()
                .id(1L)
                .email("cliente@petsalud.cl")
                .password("Prueba1234")
                .nombre("Cliente")
                .apellido("Prueba")
                .telefono("912345678")
                .direccion("Santiago")
                .rol(Rol.CLIENTE)
                .build();
    }

    @Test
    void debeRegistrarUsuarioCorrectamente() {

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertNotNull(resultado);
        assertEquals("cliente@petsalud.cl", resultado.getEmail());
        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertNull(resultado.getId());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void debeAlmacenarPasswordConBCrypt() {

        String passwordOriginal = usuario.getPassword();

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertNotEquals(passwordOriginal, resultado.getPassword());

        assertTrue(passwordEncoder.matches(
                passwordOriginal, resultado.getPassword()));

        assertFalse(passwordEncoder.matches(
                "PasswordIncorrecta", resultado.getPassword()));
    }

    @Test
    void debeImpedirRegistroComoAdministrador() {

        usuario.setRol(Rol.ADMIN);

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertEquals(Rol.CLIENTE, resultado.getRol());
    }

    @Test
    void debeImpedirRegistroComoVeterinario() {

        usuario.setRol(Rol.VETERINARIO);

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertEquals(Rol.CLIENTE, resultado.getRol());
    }

    @Test
    void debeImpedirAsignacionDeIdDuranteRegistro() {

        usuario.setId(999L);

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertNull(resultado.getId());
    }

    @Test
    void debeEliminarRelacionesEnviadasDuranteRegistro() {

        usuario.setMascotas(List.of(new Mascota()));
        usuario.setVentas(List.of(new Venta()));
        usuario.setRecompensas(List.of(new Recompensa()));
        usuario.setNotificaciones(List.of(new Notificacion()));

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertNull(resultado.getMascotas());
        assertNull(resultado.getVentas());
        assertNull(resultado.getRecompensas());
        assertNull(resultado.getNotificaciones());
    }

    @Test
    void debeRechazarEmailDuplicado() {

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario(usuario));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void debeRechazarEmailNulo() {

        usuario.setEmail(null);

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario(usuario));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debeRechazarEmailVacio() {

        usuario.setEmail(" ");

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario(usuario));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debeRechazarPasswordNula() {

        usuario.setPassword(null);

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario(usuario));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debeRechazarPasswordDemasiadoCorta() {

        usuario.setPassword("1234567");

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario(usuario));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void debeAceptarPasswordDeOchoCaracteres() {

        usuario.setPassword("12345678");

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(usuario);

        assertTrue(passwordEncoder.matches(
                "12345678", resultado.getPassword()));
    }

    @Test
    void debeObtenerUsuarioPorId() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.obtenerUsuarioPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(usuario, resultado.get());
    }

    @Test
    void debeRetornarVacioSiUsuarioNoExiste() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(
                usuarioService.obtenerUsuarioPorId(99L).isEmpty());
    }

    @Test
    void debeObtenerUsuarioPorEmail() {

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.obtenerUsuarioPorEmail(
                        usuario.getEmail());

        assertTrue(resultado.isPresent());
        assertEquals(usuario, resultado.get());
    }

    @Test
    void debeActualizarDatosPersonalesSinModificarPrivilegios() {

        Usuario datosActualizados = Usuario.builder()
                .id(999L)
                .nombre("Nombre Actualizado")
                .apellido("Apellido Actualizado")
                .telefono("987654321")
                .direccion("Huechuraba")
                .email("otro@petsalud.cl")
                .password("OtraPassword123")
                .rol(Rol.ADMIN)
                .build();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado =
                usuarioService.actualizarUsuario(
                        1L, datosActualizados);

        assertEquals("Nombre Actualizado", resultado.getNombre());
        assertEquals("Apellido Actualizado", resultado.getApellido());
        assertEquals("987654321", resultado.getTelefono());
        assertEquals("Huechuraba", resultado.getDireccion());

        assertEquals(1L, resultado.getId());
        assertEquals("cliente@petsalud.cl", resultado.getEmail());
        assertEquals("Prueba1234", resultado.getPassword());
        assertEquals(Rol.CLIENTE, resultado.getRol());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void debeRechazarActualizacionDeUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.actualizarUsuario(99L, usuario));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void debeEliminarUsuario() {

        usuarioService.eliminarUsuario(1L);

        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void debeListarUsuarios() {

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario));

        List<Usuario> resultado =
                usuarioService.listarUsuarios();

        assertEquals(1, resultado.size());
        assertEquals(usuario, resultado.get(0));
    }

    @Test
    void noDebeExponerPasswordEnJson() throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(usuario);

        assertFalse(mapper.readTree(json).has("password"));
        assertFalse(json.contains("Prueba1234"));
        assertTrue(json.contains("cliente@petsalud.cl"));
    }

    @Test
    void debePermitirRecibirPasswordDesdeJson() throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        String json = """
                {
                    "email": "nuevo@petsalud.cl",
                    "password": "Prueba1234",
                    "nombre": "Nuevo cliente"
                }
                """;

        Usuario resultado =
                mapper.readValue(json, Usuario.class);

        assertEquals("Prueba1234", resultado.getPassword());
        assertEquals("nuevo@petsalud.cl", resultado.getEmail());
    }
}
