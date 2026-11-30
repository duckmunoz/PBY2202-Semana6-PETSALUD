
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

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
    private Venta venta;

    @BeforeEach
    void setUp() {

        usuario = Usuario.builder()
                .id(1L)
                .nombre("Cliente Prueba")
                .rol(Rol.CLIENTE)
                .build();

        producto1 = Producto.builder()
                .id(1L)
                .nombre("Alimento para perros")
                .precio(new BigDecimal("15000"))
                .stock(10)
                .build();

        producto2 = Producto.builder()
                .id(2L)
                .nombre("Collar")
                .precio(new BigDecimal("5000"))
                .stock(5)
                .build();

        venta = Venta.builder()
                .id(1L)
                .usuario(usuario)
                .productos(List.of(producto1, producto2))
                .total(new BigDecimal("20000"))
                .build();
    }

    @Test
    void debeRealizarVentaCorrectamente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(producto1, producto2));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Venta resultado = ventaService.realizarVenta(
                1L, List.of(1L, 2L));

        assertNotNull(resultado);
        assertEquals(new BigDecimal("20000"), resultado.getTotal());
        assertEquals(usuario, resultado.getUsuario());
        assertEquals(2, resultado.getProductos().size());
        assertNotNull(resultado.getFecha());

        assertEquals(9, producto1.getStock());
        assertEquals(4, producto2.getStock());

        verify(productoRepository).save(producto1);
        verify(productoRepository).save(producto2);
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void debeRechazarListaDeProductosNula() {

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(1L, null));

        verifyNoInteractions(ventaRepository);
        verifyNoInteractions(productoRepository);
    }

    @Test
    void debeRechazarListaDeProductosVacia() {

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(1L, List.of()));

        verifyNoInteractions(ventaRepository);
        verifyNoInteractions(productoRepository);
    }

    @Test
    void debeRechazarIdentificadorNulo() {

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, Arrays.asList(1L, null)));

        verifyNoInteractions(ventaRepository);
        verifyNoInteractions(productoRepository);
    }

    @Test
    void debeRechazarProductosDuplicados() {

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L, 1L)));

        verifyNoInteractions(ventaRepository);
        verifyNoInteractions(productoRepository);
    }

    @Test
    void debeRechazarUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        99L, List.of(1L)));

        verifyNoInteractions(productoRepository);
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarProductoInexistente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L, 99L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L, 99L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarProductoSinStock() {

        producto1.setStock(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarStockNegativo() {

        producto1.setStock(-1);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarStockNulo() {

        producto1.setStock(null);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarPrecioNegativo() {

        producto1.setPrecio(new BigDecimal("-1000"));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debeRechazarPrecioNulo() {

        producto1.setPrecio(null);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L)));

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void noDebeDescontarStockSiOtroProductoEstaAgotado() {

        producto2.setStock(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(producto1, producto2));

        assertThrows(IllegalArgumentException.class, () ->
                ventaService.realizarVenta(
                        1L, List.of(1L, 2L)));

        assertEquals(10, producto1.getStock());
        assertEquals(0, producto2.getStock());

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void debePermitirVentaConUltimaUnidadDisponible() {

        producto1.setStock(1);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(producto1));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Venta resultado = ventaService.realizarVenta(
                1L, List.of(1L));

        assertEquals(0, producto1.getStock());
        assertEquals(new BigDecimal("15000"), resultado.getTotal());

        verify(productoRepository).save(producto1);
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void debeObtenerVentaPorId() {

        when(ventaRepository.findById(1L))
                .thenReturn(Optional.of(venta));

        Optional<Venta> resultado =
                ventaService.obtenerVentaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(venta, resultado.get());
    }

    @Test
    void debeRetornarVacioSiVentaNoExiste() {

        when(ventaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(
                ventaService.obtenerVentaPorId(99L).isEmpty());
    }

    @Test
    void debeListarVentasPorUsuario() {

        when(ventaRepository.findByUsuarioId(1L))
                .thenReturn(List.of(venta));

        List<Venta> resultado =
                ventaService.listarVentasPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertEquals(venta, resultado.get(0));
    }

    @Test
    void debeListarTodasLasVentas() {

        when(ventaRepository.findAll())
                .thenReturn(List.of(venta));

        List<Venta> resultado =
                ventaService.listarTodasLasVentas();

        assertEquals(1, resultado.size());
        assertEquals(venta, resultado.get(0));
    }
}
