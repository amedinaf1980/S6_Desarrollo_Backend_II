package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteMedicoService;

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
    void debeAgregarRegistroMedicoCorrectamente() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Control general")
                .diagnostico("Buen estado de salud")
                .tratamiento("Ninguno")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExpedienteMedico resultado = expedienteMedicoService.agregarRegistro(
                1L,
                2L,
                registro
        );

        assertNotNull(resultado);
        assertNotNull(resultado.getFecha());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        assertEquals("Control general", resultado.getDescripcion());
        assertEquals("Buen estado de salud", resultado.getDiagnostico());
        assertEquals("Ninguno", resultado.getTratamiento());

        verify(expedienteMedicoRepository).save(registro);
    }

    @Test
    void debeFallarSiMascotaNoExiste() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Control general")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(
                        1L,
                        2L,
                        registro
                )
        );

        verify(expedienteMedicoRepository, never()).save(any(ExpedienteMedico.class));
    }

    @Test
    void debeFallarSiVeterinarioNoExiste() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Control general")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(
                        1L,
                        2L,
                        registro
                )
        );

        verify(expedienteMedicoRepository, never()).save(any(ExpedienteMedico.class));
    }

    @Test
    void debeObtenerRegistroPorId() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .id(1L)
                .descripcion("Control general")
                .build();

        when(expedienteMedicoRepository.findById(1L))
                .thenReturn(Optional.of(registro));

        Optional<ExpedienteMedico> resultado =
                expedienteMedicoService.obtenerRegistroPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(registro, resultado.get());
    }

    @Test
    void debeEliminarRegistro() {
        expedienteMedicoService.eliminarRegistro(1L);

        verify(expedienteMedicoRepository).deleteById(1L);
    }
}