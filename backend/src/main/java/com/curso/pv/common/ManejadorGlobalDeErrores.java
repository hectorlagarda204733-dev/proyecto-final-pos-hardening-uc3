package com.curso.pv.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

// VULNERABILIDAD: devuelve el stack trace completo y la clase de la excepcion al cliente
@RestControllerAdvice
public class ManejadorGlobalDeErrores {

    // Las validaciones de precio, cantidad y descuento no filtran el stack trace.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(ResponseStatusException excepcion) {
        return ResponseEntity.status(excepcion.getStatusCode())
                .body(Map.of("error", excepcion.getReason() != null ? excepcion.getReason() : "Solicitud no valida"));
    }

    @ExceptionHandler(Exception.class)
    public Map<String, Object> manejar(Exception excepcion) {
        StringWriter buffer = new StringWriter();
        excepcion.printStackTrace(new PrintWriter(buffer));

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("error", excepcion.getClass().getName());
        respuesta.put("mensaje", excepcion.getMessage());
        respuesta.put("stackTrace", buffer.toString());
        respuesta.put("causa", excepcion.getCause() != null ? excepcion.getCause().toString() : null);
        return respuesta;
    }
}
