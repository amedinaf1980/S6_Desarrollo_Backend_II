package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import com.petsalud.backendpetsalud.service.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario usuario;
    private Producto producto1;
    private Producto producto2;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L)
                .email("cliente@petsalud.cl")
                .nombre("Pedro")
                .rol(Rol.CLIENTE)
                .build();

        producto1 = Producto.builder()
                .id(1L)
                .nombre("Alimento Premium")
                .precio(new BigDecimal("15000"))
                .stock(5)
                .categoria("Alimentos")
                .build();

        producto2 = Producto.builder()
                .id(2L)
                .nombre("Juguete")
                .precio(new BigDecimal("5000"))
                .stock(3)
                .categoria("Accesorios")
                .build();
    }

    @Test
    void debeRealizarVentaCorrectamente() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(Arrays.asList(1L, 2L)))
                .thenReturn(Arrays.asList(producto1, producto2));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Venta resultado = ventaService.realizarVenta(
                1L,
                Arrays.asList(1L, 2L)
        );

        assertNotNull(resultado);
        assertEquals(usuario, resultado.getUsuario());
        assertEquals(2, resultado.getProductos().size());
        assertEquals(new BigDecimal("20000"), resultado.getTotal());
        assertNotNull(resultado.getFecha());

        assertEquals(4, producto1.getStock());
        assertEquals(2, producto2.getStock());

        verify(productoRepository, times(2)).save(any(Producto.class));
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void debeFallarSiUsuarioNoExiste() {
        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(
                        99L,
                        Collections.singletonList(1L)
                )
        );

        verify(productoRepository, never()).findAllById(anyList());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void debeFallarSiFaltaUnProducto() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(Arrays.asList(1L, 2L)))
                .thenReturn(Collections.singletonList(producto1));

        assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(
                        1L,
                        Arrays.asList(1L, 2L)
                )
        );

        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void debeFallarSiProductoNoTieneStock() {
        producto1.setStock(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(Collections.singletonList(1L)))
                .thenReturn(Collections.singletonList(producto1));

        assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(
                        1L,
                        Collections.singletonList(1L)
                )
        );

        verify(productoRepository, never()).save(any(Producto.class));
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void debeObtenerVentaPorId() {
        Venta venta = Venta.builder()
                .id(1L)
                .usuario(usuario)
                .total(new BigDecimal("15000"))
                .build();

        when(ventaRepository.findById(1L))
                .thenReturn(Optional.of(venta));

        Optional<Venta> resultado =
                ventaService.obtenerVentaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(venta, resultado.get());
    }

    @Test
    void debeListarVentasPorUsuario() {
        Venta venta = Venta.builder()
                .id(1L)
                .usuario(usuario)
                .total(new BigDecimal("15000"))
                .build();

        when(ventaRepository.findByUsuarioId(1L))
                .thenReturn(Collections.singletonList(venta));

        var resultado = ventaService.listarVentasPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertEquals(venta, resultado.get(0));
    }
}