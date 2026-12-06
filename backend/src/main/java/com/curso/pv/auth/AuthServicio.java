package com.curso.pv.auth;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioConsultasInseguras;
import com.curso.pv.usuario.UsuarioRepositorio;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServicio {

    private final UsuarioRepositorio usuarios;
    private final UsuarioConsultasInseguras consultas;
    private final ServicioAuditoria auditoria;

    public AuthServicio(UsuarioRepositorio usuarios,
                        UsuarioConsultasInseguras consultas,
                        ServicioAuditoria auditoria) {
        this.usuarios = usuarios;
        this.consultas = consultas;
        this.auditoria = auditoria;
    }

    // El registro publico solo crea cuentas de vendedor.
    @Transactional
    public Map<String, Object> registrar(Map<String, String> datos, HttpServletRequest request) {
        Map<String, Object> respuesta = new HashMap<>();

        String username = datos.get("username");
        String password = datos.get("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            respuesta.put("error", "Faltan datos de registro");
            return respuesta;
        }

        // El registro público no puede asignar privilegios. Los administradores
        // se crean únicamente a través del módulo protegido de usuarios.
        if (datos.containsKey("rol") && !"VENDEDOR".equalsIgnoreCase(datos.get("rol"))) {
            respuesta.put("error", "El rol no puede elegirse en el registro público");
            return respuesta;
        }

        // La comprobacion de duplicados usa una consulta parametrizada.
        Usuario existente = consultas.porUsername(username);
        if (existente != null) {
            respuesta.put("error", "El usuario ya existe");
            return respuesta;
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        // VULNERABILIDAD: password en texto plano
        usuario.setPassword(password);
        usuario.setNombre(datos.getOrDefault("nombre", username));
        usuario.setEmail(datos.get("email"));
        usuario.setRol("VENDEDOR");
        usuario.setActivo(true);

        Usuario guardado = usuarios.save(usuario);

        auditoria.registrar(guardado.getId(), guardado.getUsername(), "REGISTRO", "USUARIO",
                guardado.getId(), datos, request);

        respuesta.put("mensaje", "Usuario registrado");
        respuesta.put("usuario", Map.of("id", guardado.getId(),
                "username", guardado.getUsername(), "rol", guardado.getRol()));
        return respuesta;
    }
}
