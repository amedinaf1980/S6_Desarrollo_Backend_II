package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Usuario crearUsuario(String email, Rol rol) {
        return Usuario.builder()
                .id(1L)
                .email(email)
                .password(passwordEncoder.encode("123456"))
                .nombre("Usuario Test")
                .rol(rol)
                .build();
    }

    @Test
    void debeRechazarAccesoSinAutenticacion() throws Exception {
        mockMvc.perform(
                get("/api/expedientes/1")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoDebeAccederAExpedientes() throws Exception {
        Usuario cliente = crearUsuario(
                "cliente@petsalud.cl",
                Rol.CLIENTE
        );

        when(usuarioRepository.findByEmail("cliente@petsalud.cl"))
                .thenReturn(Optional.of(cliente));

        mockMvc.perform(
                get("/api/expedientes/1")
                        .with(httpBasic(
                                "cliente@petsalud.cl",
                                "123456"
                        ))
        ).andExpect(status().isForbidden());
    }

    @Test
    void veterinarioDebePoderAccederAExpedientes() throws Exception {
        Usuario veterinario = crearUsuario(
                "veterinario@petsalud.cl",
                Rol.VETERINARIO
        );

        when(usuarioRepository.findByEmail("veterinario@petsalud.cl"))
                .thenReturn(Optional.of(veterinario));

        mockMvc.perform(
                get("/api/expedientes/1")
                        .with(httpBasic(
                                "veterinario@petsalud.cl",
                                "123456"
                        ))
        ).andExpect(status().isNotFound());
    }

    @Test
    void adminDebePoderAccederAExpedientes() throws Exception {
        Usuario admin = crearUsuario(
                "admin@petsalud.cl",
                Rol.ADMIN
        );

        when(usuarioRepository.findByEmail("admin@petsalud.cl"))
                .thenReturn(Optional.of(admin));

        mockMvc.perform(
                get("/api/expedientes/1")
                        .with(httpBasic(
                                "admin@petsalud.cl",
                                "123456"
                        ))
        ).andExpect(status().isNotFound());
    }
}