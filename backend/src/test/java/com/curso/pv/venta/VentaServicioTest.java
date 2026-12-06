package com.curso.pv.venta;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.producto.Producto;
import com.curso.pv.producto.ProductoRepositorio;
import com.curso.pv.security.UsuarioActual;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class VentaServicioTest {
    @Mock VentaRepositorio ventas;
    @Mock VentaConsultasInseguras consultasVenta;
    @Mock VentaItemRepositorio items;
    @Mock ProductoRepositorio productos;
    @Mock MovimientoInventarioRepositorio movimientos;
    @Mock MovimientoConsultasInseguras consultasMovimiento;
    @Mock ServicioAuditoria auditoria;
    @Mock UsuarioActual usuarioActual;

    VentaServicio servicio;
    Producto producto;

    @BeforeEach
    void preparar() {
        servicio = new VentaServicio(ventas, consultasVenta, items, productos,
                movimientos, consultasMovimiento, auditoria, usuarioActual);
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Producto de laboratorio");
        producto.setPrecio(new BigDecimal("5.50"));
        producto.setStock(10);
    }

    @Test
    void agregaElPrecioDelCatalogo() {
        when(productos.findById(1L)).thenReturn(Optional.of(producto));

        var carrito = servicio.agregarAlCarrito(1L, 1, new MockHttpServletRequest());

        assertEquals(new BigDecimal("5.50"), carrito.get(0).get("precioUnit"));
        assertEquals(new BigDecimal("5.50"), carrito.get(0).get("subtotal"));
    }

    @Test
    void rechazaDescuentoDeUnVendedorSinCrearVenta() {
        when(productos.findById(1L)).thenReturn(Optional.of(producto));
        MockHttpServletRequest request = new MockHttpServletRequest();
        servicio.agregarAlCarrito(1L, 1, request);

        var error = assertThrows(ResponseStatusException.class,
                () -> servicio.checkout(Map.of("descuento", "5.50"), request));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(ventas, never()).save(any(Venta.class));
    }
}
