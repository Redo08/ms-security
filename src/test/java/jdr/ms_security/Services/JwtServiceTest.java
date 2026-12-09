package jdr.ms_security.Services;

import io.jsonwebtoken.JwtException;
import jdr.ms_security.Models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = createService("a".repeat(64));

        user = new User("Ana", "ana@example.com", "hash", false);
        user.set_id("64b7f0c2a1b2c3d4e5f60718");
    }

    @Test
    void elTokenGeneradoEsValidoYConservaLosDatosDelUsuario() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.validateToken(token));

        User result = jwtService.getUserFromToken(token);
        assertEquals(user.get_id(), result.get_id());
        assertEquals(user.getName(), result.getName());
        assertEquals(user.getEmail(), result.getEmail());
        // La contraseña nunca debe viajar en el token
        assertNull(result.getPassword());
    }

    @Test
    void rechazaUnTokenExpirado() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1_000L);

        String token = jwtService.generateToken(user);

        assertFalse(jwtService.validateToken(token));
        assertNull(jwtService.getUserFromToken(token));
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        JwtService otherService = createService("b".repeat(64));

        String token = otherService.generateToken(user);

        assertFalse(jwtService.validateToken(token));
        assertNull(jwtService.getUserFromToken(token));
    }

    @Test
    void aceptaTokensDeOtraInstanciaConLaMismaClave() {
        // Simula un reinicio del servicio o una segunda réplica
        String token = createService("a".repeat(64)).generateToken(user);

        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void noArrancaConUnaClaveDemasiadoCorta() {
        assertThrows(JwtException.class, () -> createService("a".repeat(63)));
    }

    // Sin levantar Spring, los valores de @Value se asignan a mano
    private static JwtService createService(String secret) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", secret);
        ReflectionTestUtils.setField(service, "expiration", 3_600_000L);
        service.initSecretKey();
        return service;
    }
}
