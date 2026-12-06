package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioConsultasInsegurasTest {
    @Mock ConsultasInseguras consultas;
    @Mock EntityManager gestor;
    @Mock TypedQuery<Usuario> query;

    @Test
    void inicioDeSesionTambienVinculaElUsername() {
        String payload = "admin' -- ";
        when(consultas.gestor()).thenReturn(gestor);
        when(gestor.createQuery(anyString(), eq(Usuario.class))).thenReturn(query);
        when(query.setParameter("username", payload)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        new UsuarioConsultasInseguras(consultas).porUsername(payload);

        verify(gestor).createQuery("SELECT u FROM Usuario u WHERE u.username = :username", Usuario.class);
        verify(query).setParameter("username", payload);
    }

    @Test
    void payloadDeBusquedaSeVinculaComoDatoYNoComoSql() {
        String payload = "nada%' OR '1'='1' -- ";
        when(consultas.gestor()).thenReturn(gestor);
        when(gestor.createQuery(anyString(), eq(Usuario.class))).thenReturn(query);
        when(query.setParameter(eq("texto"), anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        var resultado = new UsuarioConsultasInseguras(consultas).buscar(payload);

        assertEquals(0, resultado.size());
        verify(gestor).createQuery("SELECT u FROM Usuario u WHERE LOWER(u.nombre) LIKE :texto "
                + "OR LOWER(u.username) LIKE :texto ORDER BY u.nombre", Usuario.class);
        verify(query).setParameter("texto", "%" + payload.toLowerCase(Locale.ROOT) + "%");
    }
}
