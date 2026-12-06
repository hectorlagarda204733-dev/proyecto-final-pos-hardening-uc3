package com.curso.pv.auth;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import com.curso.pv.usuario.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServicioTest {

    @Mock UsuarioRepositorio usuarios;
    @Mock UsuarioConsultasInseguras consultas;
    @Mock ServicioAuditoria auditoria;
    @Mock HttpServletRequest request;
    @InjectMocks AuthServicio servicio;

    @Test
    void rechazaRolAdminEnRegistroPublico() {
        var resultado = servicio.registrar(Map.of(
                "username", "prueba", "password", "SoloLaboratorio", "rol", "ADMIN"), request);

        assertNotNull(resultado.get("error"));
        verify(usuarios, never()).save(any(Usuario.class));
    }

    @Test
    void registroNormalSoloAsignaVendedorYOcultaPassword() {
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario usuario = invocacion.getArgument(0);
            usuario.setId(99L);
            return usuario;
        });

        var resultado = servicio.registrar(Map.of(
                "username", "prueba", "password", "SoloLaboratorio"), request);

        @SuppressWarnings("unchecked")
        Map<String, Object> usuario = (Map<String, Object>) resultado.get("usuario");
        assertEquals("VENDEDOR", usuario.get("rol"));
        assertFalse(usuario.containsKey("password"));
        verify(usuarios).save(any(Usuario.class));
    }
}
