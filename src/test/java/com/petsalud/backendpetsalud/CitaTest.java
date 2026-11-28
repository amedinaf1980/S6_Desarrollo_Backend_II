package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.service.CitaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.petsalud.backendpetsalud.entity.Rol;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaTest {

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

    @BeforeEach
    void setUp() {
        mascota = Mascota.builder()
                .id(1L)
                .nombre("Firulais")
                .especie("Perro")
                .build();

        veterinario = Usuario.builder()
                .id(2L)
                .email("veterinario@petsalud.cl")
                .nombre("Juan")
                .rol(com.petsalud.backendpetsalud.entity.Rol.VETERINARIO)
                .build();
    }

    @Test
    void debeAgendarCitaCorrectamente() {
        LocalDateTime fechaHora = LocalDateTime.of(2026, 12, 1, 10, 0);

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        Cita citaGuardada = Cita.builder()
                .id(1L)
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaHora)
                .motivo("Control general")
                .estado("Agendada")
                .build();

        when(citaRepository.save(any(Cita.class))).thenReturn(citaGuardada);

        Cita resultado = citaService.agendarCita(
                1L,
                2L,
                fechaHora,
                "Control general"
        );

        assertNotNull(resultado);
        assertEquals("Agendada", resultado.getEstado());
        assertEquals(fechaHora, resultado.getFechaHora());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());

        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void debeFallarSiMascotaNoExiste() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(
                        1L,
                        2L,
                        LocalDateTime.of(2026, 12, 1, 10, 0),
                        "Control general"
                )
        );

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void debeFallarSiVeterinarioNoExiste() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(
                        1L,
                        2L,
                        LocalDateTime.of(2026, 12, 1, 10, 0),
                        "Control general"
                )
        );

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void debeActualizarEstadoDeCita() {
        Cita cita = Cita.builder()
                .id(1L)
                .estado("Agendada")
                .build();

        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(any(Cita.class))).thenReturn(cita);

        Cita resultado = citaService.actualizarEstadoCita(1L, "Completada");

        assertEquals("Completada", resultado.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void debeFallarAlActualizarCitaInexistente() {
        when(citaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(99L, "Completada")
        );

        verify(citaRepository, never()).save(any(Cita.class));
    }
    @Test
void debeFallarSiVeterinarioYaTieneCitaEnEseHorario() {
    Long mascotaId = 1L;
    Long veterinarioId = 2L;
    LocalDateTime fechaHora = LocalDateTime.of(2026, 12, 1, 10, 0);

    Mascota mascota = Mascota.builder()
            .id(mascotaId)
            .nombre("Firulais")
            .build();

    Usuario veterinario = Usuario.builder()
            .id(veterinarioId)
            .nombre("Dr. Veterinario")
            .rol(Rol.VETERINARIO)
            .build();

    when(mascotaRepository.findById(mascotaId))
            .thenReturn(Optional.of(mascota));

    when(usuarioRepository.findById(veterinarioId))
            .thenReturn(Optional.of(veterinario));

    when(citaRepository.existsByVeterinarioIdAndFechaHora(veterinarioId, fechaHora))
            .thenReturn(true);

    assertThrows(IllegalArgumentException.class, () ->
            citaService.agendarCita(
                    mascotaId,
                    veterinarioId,
                    fechaHora,
                    "Control"
            )
    );

    verify(citaRepository, never()).save(any(Cita.class));
}
@Test
void debeCancelarCitaSinEliminarla() {
    Cita cita = Cita.builder()
            .id(1L)
            .estado("Agendada")
            .build();

    when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));
    when(citaRepository.save(any(Cita.class))).thenReturn(cita);

    citaService.cancelarCita(1L);

    assertEquals("Cancelada", cita.getEstado());
    verify(citaRepository).save(cita);
    verify(citaRepository, never()).deleteById(1L);
}
@Test
void debeFallarSiEstadoDeCitaEsInvalido() {
    assertThrows(
            IllegalArgumentException.class,
            () -> citaService.actualizarEstadoCita(1L, "EstadoInvalido")
    );

    verify(citaRepository, never()).save(any(Cita.class));
}
}