package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class CitaServiceImpl implements CitaService {

    private static final Set<String> ESTADOS_VALIDOS =
            Set.of("Agendada", "Completada", "Cancelada");

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public Cita agendarCita(
            Long mascotaId,
            Long veterinarioId,
            LocalDateTime fechaHora,
            String motivo) {

        if (fechaHora == null ||
                !fechaHora.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "La fecha debe ser futura");
        }

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio");
        }

        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Mascota no encontrada"));

        Usuario veterinario =
                usuarioRepository.findById(veterinarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Veterinario no encontrado"));

        if (veterinario.getRol() != Rol.VETERINARIO) {
            throw new IllegalArgumentException(
                    "El usuario no es veterinario");
        }

        boolean horarioOcupado =
                citaRepository
                .existsByVeterinarioIdAndFechaHoraAndEstadoNot(
                        veterinarioId,
                        fechaHora,
                        "Cancelada");

        if (horarioOcupado) {
            throw new IllegalArgumentException(
                    "El veterinario no tiene disponibilidad");
        }

        Cita cita = Cita.builder()
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaHora)
                .motivo(motivo)
                .estado("Agendada")
                .build();

        return citaRepository.save(cita);
    }

    @Override
    public Optional<Cita> obtenerCitaPorId(Long id) {
        return citaRepository.findById(id);
    }

    @Override
    @Transactional
    public Cita actualizarEstadoCita(
            Long id, String nuevoEstado) {

        if (nuevoEstado == null ||
                !ESTADOS_VALIDOS.contains(nuevoEstado)) {

            throw new IllegalArgumentException(
                    "Estado de cita invalido");
        }

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cita no encontrada"));

        if (!"Agendada".equals(cita.getEstado())) {
            throw new IllegalArgumentException(
                    "La cita ya fue finalizada");
        }

        cita.setEstado(nuevoEstado);

        return citaRepository.save(cita);
    }

    @Override
    @Transactional
    public void cancelarCita(Long id) {
        actualizarEstadoCita(id, "Cancelada");
    }

    @Override
    public List<Cita> listarCitasPorMascota(Long mascotaId) {
        return citaRepository.findByMascotaId(mascotaId);
    }

    @Override
    public List<Cita> listarCitasPorVeterinario(
            Long veterinarioId) {

        return citaRepository.findByVeterinarioId(veterinarioId);
    }

    @Override
    public List<Cita> listarCitasEntreFechas(
            LocalDateTime inicio, LocalDateTime fin) {

        if (inicio == null || fin == null ||
                inicio.isAfter(fin)) {

            throw new IllegalArgumentException(
                    "Rango de fechas invalido");
        }

        return citaRepository.findByFechaHoraBetween(inicio, fin);
    }
}