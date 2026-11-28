package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CitaService citaService;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void configurarUsuario() {
        Usuario cliente = Usuario.builder()
                .id(1L)
                .email("cliente@petsalud.cl")
                .password(passwordEncoder.encode("123456"))
                .nombre("Usuario Test")
                .rol(Rol.CLIENTE)
                .build();

        when(usuarioRepository.findByEmail("cliente@petsalud.cl"))
                .thenReturn(Optional.of(cliente));
    }

    @Test
    void debeObtenerCitaPorId() throws Exception {
        Cita cita = Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.of(2026, 12, 1, 10, 0))
                .estado("Agendada")
                .motivo("Control")
                .build();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(cita));

        mockMvc.perform(
                get("/api/citas/1")
                        .with(httpBasic("cliente@petsalud.cl", "123456"))
        ).andExpect(status().isOk());
    }

    @Test
    void debeRetornar404SiCitaNoExiste() throws Exception {
        when(citaService.obtenerCitaPorId(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                get("/api/citas/99")
                        .with(httpBasic("cliente@petsalud.cl", "123456"))
        ).andExpect(status().isNotFound());
    }

    @Test
    void debeListarCitasPorMascota() throws Exception {
        when(citaService.listarCitasPorMascota(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                get("/api/citas/mascota/1")
                        .with(httpBasic("cliente@petsalud.cl", "123456"))
        ).andExpect(status().isOk());
    }

    @Test
    void debeListarCitasPorVeterinario() throws Exception {
        when(citaService.listarCitasPorVeterinario(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(
                get("/api/citas/veterinario/1")
                        .with(httpBasic("cliente@petsalud.cl", "123456"))
        ).andExpect(status().isOk());
    }

    @Test
    void debeListarCitasEntreFechas() throws Exception {
        when(citaService.listarCitasEntreFechas(
                LocalDateTime.of(2026, 12, 1, 0, 0),
                LocalDateTime.of(2026, 12, 31, 23, 59)
        )).thenReturn(Collections.emptyList());

        mockMvc.perform(
                get("/api/citas/entre-fechas")
                        .param("inicio", "2026-12-01T00:00:00")
                        .param("fin", "2026-12-31T23:59:00")
                        .with(httpBasic("cliente@petsalud.cl", "123456"))
        ).andExpect(status().isOk());
    }
}