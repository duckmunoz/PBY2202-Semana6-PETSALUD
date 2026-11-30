
package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ExpedienteMedicoRepository expedienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String PASSWORD = "Prueba1234";

    private Usuario cliente;
    private Usuario otroCliente;
    private Usuario veterinario;
    private Usuario admin;
    private Mascota mascota;
    private Cita cita;
    private ExpedienteMedico expediente;

    private Usuario crearUsuario(String email, Rol rol) {

        return usuarioRepository.save(
                Usuario.builder()
                        .email(email)
                        .password(passwordEncoder.encode(PASSWORD))
                        .nombre("Usuario de prueba")
                        .rol(rol)
                        .build());
    }

    @BeforeEach
    void setUp() {

        cliente = crearUsuario(
                "cliente@test.cl", Rol.CLIENTE);

        otroCliente = crearUsuario(
                "otro@test.cl", Rol.CLIENTE);

        veterinario = crearUsuario(
                "vet@test.cl", Rol.VETERINARIO);

        admin = crearUsuario(
                "admin@test.cl", Rol.ADMIN);

        mascota = mascotaRepository.save(
                Mascota.builder()
                        .nombre("Luna")
                        .especie("Perro")
                        .propietario(cliente)
                        .build());

        cita = citaRepository.save(
                Cita.builder()
                        .mascota(mascota)
                        .veterinario(veterinario)
                        .estado("Agendada")
                        .motivo("Control general")
                        .fechaHora(LocalDateTime.now().plusDays(2))
                        .build());

        expediente = expedienteRepository.save(
                ExpedienteMedico.builder()
                        .mascota(mascota)
                        .veterinario(veterinario)
                        .descripcion("Control general")
                        .diagnostico("Paciente saludable")
                        .tratamiento("Control preventivo")
                        .fecha(LocalDateTime.now())
                        .build());
    }

    @Test
    void debeRechazarAccesoSinAutenticacion() throws Exception {

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void debeRechazarPasswordIncorrecta() throws Exception {

        mockMvc.perform(get("/api/productos")
                .with(httpBasic(
                        cliente.getEmail(), "Incorrecta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void debeRechazarUsuarioInexistente() throws Exception {

        mockMvc.perform(get("/api/productos")
                .with(httpBasic(
                        "inexistente@test.cl", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void debePermitirAutenticacionCorrecta() throws Exception {

        mockMvc.perform(get("/api/productos")
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoDebeListarUsuarios() throws Exception {

        mockMvc.perform(get("/api/usuarios")
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void veterinarioNoDebeListarUsuarios() throws Exception {

        mockMvc.perform(get("/api/usuarios")
                .with(httpBasic(
                        veterinario.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorDebeListarUsuarios() throws Exception {

        mockMvc.perform(get("/api/usuarios")
                .with(httpBasic(
                        admin.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void clienteDebeConsultarPerfilPropio() throws Exception {

        mockMvc.perform(
                get("/api/usuarios/" + cliente.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email")
                        .value(cliente.getEmail()))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void clienteNoDebeConsultarPerfilAjeno() throws Exception {

        mockMvc.perform(
                get("/api/usuarios/" + otroCliente.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoDebeEliminarUsuarios() throws Exception {

        mockMvc.perform(
                delete("/api/usuarios/" + otroCliente.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteDebeConsultarMascotaPropia() throws Exception {

        mockMvc.perform(
                get("/api/mascotas/" + mascota.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Luna"));
    }

    @Test
    void clienteNoDebeConsultarMascotaAjena() throws Exception {

        mockMvc.perform(
                get("/api/mascotas/" + mascota.getId())
                .with(httpBasic(
                        otroCliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteDebeConsultarCitaPropia() throws Exception {

        mockMvc.perform(
                get("/api/citas/" + cita.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado")
                        .value("Agendada"));
    }

    @Test
    void clienteNoDebeConsultarCitaAjena() throws Exception {

        mockMvc.perform(
                get("/api/citas/" + cita.getId())
                .with(httpBasic(
                        otroCliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoDebeCompletarCitas() throws Exception {

        mockMvc.perform(
                put("/api/citas/" + cita.getId() + "/estado")
                .param("estado", "Completada")
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void veterinarioDebeCompletarCitaAsignada() throws Exception {

        mockMvc.perform(
                put("/api/citas/" + cita.getId() + "/estado")
                .param("estado", "Completada")
                .with(httpBasic(
                        veterinario.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado")
                        .value("Completada"));
    }

    @Test
    void clienteNoDebeConsultarExpedientes() throws Exception {

        mockMvc.perform(
                get("/api/expedientes/" + expediente.getId())
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void veterinarioDebeConsultarExpedientes() throws Exception {

        mockMvc.perform(
                get("/api/expedientes/" + expediente.getId())
                .with(httpBasic(
                        veterinario.getEmail(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnostico")
                        .value("Paciente saludable"));
    }

    @Test
    void administradorDebeConsultarExpedientes() throws Exception {

        mockMvc.perform(
                get("/api/expedientes/" + expediente.getId())
                .with(httpBasic(
                        admin.getEmail(), PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoDebeCrearProductos() throws Exception {

        mockMvc.perform(post("/api/productos")
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nombre": "Alimento",
                            "precio": 10000,
                            "stock": 10
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoDebeListarTodasLasVentas() throws Exception {

        mockMvc.perform(get("/api/ventas")
                .with(httpBasic(
                        cliente.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void administradorDebeListarTodasLasVentas() throws Exception {

        mockMvc.perform(get("/api/ventas")
                .with(httpBasic(
                        admin.getEmail(), PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void debePermitirRegistroPublico() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "nuevo@test.cl",
                            "password": "Nueva1234",
                            "nombre": "Nuevo cliente",
                            "rol": "CLIENTE"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void registroPublicoNoDebeOtorgarRolAdmin() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "privilegios@test.cl",
                            "password": "Nueva1234",
                            "nombre": "Usuario prueba",
                            "rol": "ADMIN"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void debeDenegarRutaNoAutorizada() throws Exception {

        mockMvc.perform(get("/api/ruta-no-autorizada")
                .with(httpBasic(
                        admin.getEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }
}
