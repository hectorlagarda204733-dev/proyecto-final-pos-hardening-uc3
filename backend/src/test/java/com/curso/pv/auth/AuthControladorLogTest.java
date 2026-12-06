package com.curso.pv.auth;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.slf4j.LoggerFactory;

class AuthControladorLogTest {
    @Test
    void loginNoEscribePasswordEnLog() {
        // Solo datos inventados; no se usan credenciales de personas reales.
        String prueba = "CLAVE_DE_LABORATORIO_NO_REAL";
        AuthenticationManager autenticador = mock(AuthenticationManager.class);
        when(autenticador.authenticate(any()))
                .thenThrow(new BadCredentialsException("No autorizado"));
        AuthControlador controlador = new AuthControlador(autenticador,
                mock(HttpSessionSecurityContextRepository.class), mock(AuthServicio.class));

        Logger logger = (Logger) LoggerFactory.getLogger(AuthControlador.class);
        ListAppender<ILoggingEvent> captura = new ListAppender<>();
        captura.start();
        logger.addAppender(captura);
        try {
            assertThrows(BadCredentialsException.class, () -> controlador.login(
                    Map.of("username", "usuario_laboratorio", "password", prueba),
                    new MockHttpServletRequest()));
            assertFalse(captura.list.stream().anyMatch(evento ->
                    evento.getFormattedMessage().contains(prueba)),
                    "La contraseña de prueba apareció en el log");
        } finally {
            logger.detachAppender(captura);
            captura.stop();
        }
    }
}
