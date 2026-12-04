package com.cyberescape.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CaesarCipherTest {

    @Test
    void encryptShiftsLettersAndKeepsOtherCharacters() {
        assertEquals("DEF, ABC!", CaesarCipher.encrypt("ABC, XYZ!", 3));
    }

    @Test
    void decryptIsInverseOfEncrypt() {
        String plain = "Le Pirate Est Dans Le Reseau";
        assertEquals(plain, CaesarCipher.decrypt(CaesarCipher.encrypt(plain, 7), 7));
    }
}
