package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

/** Consultas de usuarios con parametros vinculados (incluye autenticacion). */
@Repository
public class UsuarioConsultasInseguras {

    private final ConsultasInseguras consultas;

    public UsuarioConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public Usuario porUsername(String username) {
        List<Usuario> resultado = consultas.gestor().createQuery(
                        "SELECT u FROM Usuario u WHERE u.username = :username", Usuario.class)
                .setParameter("username", username)
                .getResultList();
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public List<?> buscar(String texto) {
        String patron = "%" + (texto == null ? "" : texto.toLowerCase(Locale.ROOT)) + "%";
        return consultas.gestor().createQuery(
                        "SELECT u FROM Usuario u WHERE LOWER(u.nombre) LIKE :texto "
                                + "OR LOWER(u.username) LIKE :texto ORDER BY u.nombre", Usuario.class)
                .setParameter("texto", patron)
                .getResultList();
    }

    public List<?> porRol(String rol) {
        return consultas.gestor().createQuery(
                        "SELECT u FROM Usuario u WHERE u.rol = :rol AND u.activo = true ORDER BY u.nombre",
                        Usuario.class)
                .setParameter("rol", rol)
                .getResultList();
    }
}
