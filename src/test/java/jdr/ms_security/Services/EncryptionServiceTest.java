package jdr.ms_security.Services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class EncryptionServiceTest {

    private final EncryptionService encryptionService = new EncryptionService();

    @Test
    void convierteElTextoAlHashSha256Esperado() {
        // Vector de prueba estándar de SHA-256 para "abc"
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                encryptionService.convertSHA256("abc"));
    }

    @Test
    void contrasenasDistintasProducenHashesDistintos() {
        assertNotEquals(
                encryptionService.convertSHA256("clave123"),
                encryptionService.convertSHA256("clave124"));
    }
}
