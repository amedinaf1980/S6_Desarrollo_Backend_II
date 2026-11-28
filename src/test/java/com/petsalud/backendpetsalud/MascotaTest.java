package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.service.MascotaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario propietario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder()
                .id(1L)
                .email("cliente@petsalud.cl")
                .nombre("Pedro")
                .rol(Rol.CLIENTE)
                .build();

        mascota = Mascota.builder()
                .id(1L)
                .nombre("Firulais")
                .especie("Perro")
                .raza("Labrador")
                .fechaNacimiento(LocalDate.of(2020, 5, 10))
                .sexo("Macho")
                .build();
    }

    @Test
    void debeRegistrarMascotaConPropietario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mascota resultado = mascotaService.registrarMascota(mascota, 1L);

        assertNotNull(resultado);
        assertEquals("Firulais", resultado.getNombre());
        assertEquals("Perro", resultado.getEspecie());
        assertEquals(propietario, resultado.getPropietario());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void debeFallarSiPropietarioNoExiste() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(mascota, 99L)
        );

        verify(mascotaRepository, never()).save(any(Mascota.class));
    }

    @Test
    void debeObtenerMascotaPorId() {
        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        Optional<Mascota> resultado =
                mascotaService.obtenerMascotaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(mascota, resultado.get());
    }

    @Test
    void debeActualizarMascota() {
        Mascota mascotaActualizada = Mascota.builder()
                .nombre("Firulais Junior")
                .especie("Perro")
                .raza("Golden Retriever")
                .fechaNacimiento(LocalDate.of(2021, 3, 15))
                .sexo("Macho")
                .build();

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mascota resultado =
                mascotaService.actualizarMascota(1L, mascotaActualizada);

        assertEquals("Firulais Junior", resultado.getNombre());
        assertEquals("Golden Retriever", resultado.getRaza());
        assertEquals(LocalDate.of(2021, 3, 15), resultado.getFechaNacimiento());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void debeFallarAlActualizarMascotaInexistente() {
        Mascota mascotaActualizada = Mascota.builder()
                .nombre("Nueva mascota")
                .build();

        when(mascotaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(99L, mascotaActualizada)
        );

        verify(mascotaRepository, never()).save(any(Mascota.class));
    }

    @Test
    void debeEliminarMascota() {
        mascotaService.eliminarMascota(1L);

        verify(mascotaRepository).deleteById(1L);
    }
}