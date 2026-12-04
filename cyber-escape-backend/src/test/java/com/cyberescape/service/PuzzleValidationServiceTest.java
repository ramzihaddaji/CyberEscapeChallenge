package com.cyberescape.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.service.validation.CaesarValidator;
import com.cyberescape.service.validation.EncodingValidator;
import com.cyberescape.service.validation.ForensicsValidator;
import com.cyberescape.service.validation.HashCrackingValidator;
import com.cyberescape.service.validation.PhishingValidator;
import com.cyberescape.service.validation.PuzzleValidationService;
import com.cyberescape.service.validation.SqlInjectionValidator;
import com.cyberescape.service.validation.XssValidator;
import java.util.List;
import org.junit.jupiter.api.Test;

class PuzzleValidationServiceTest {

    private final PuzzleValidationService service = new PuzzleValidationService(
            List.of(
                    new SqlInjectionValidator(),
                    new CaesarValidator(),
                    new ForensicsValidator(),
                    new XssValidator(),
                    new EncodingValidator(),
                    new HashCrackingValidator(),
                    new PhishingValidator()));

    private Puzzle puzzle(PuzzleType type, String solution) {
        Puzzle p = new Puzzle();
        p.setType(type);
        p.setSolution(solution);
        return p;
    }

    @Test
    void sqlInjectionNeedsVulnerabilityAndFix() {
        Puzzle p = puzzle(PuzzleType.SQL_INJECTION, "n/a");
        assertTrue(service.validate(p, "C'est une SQL Injection, à corriger avec PreparedStatement"));
        assertTrue(service.validate(p, "injection SQL - requêtes paramétrées"));
        assertFalse(service.validate(p, "SQL injection"));
        assertFalse(service.validate(p, "PreparedStatement"));
        assertFalse(service.validate(p, "XSS"));
    }

    @Test
    void caesarIgnoresCaseAccentsAndExtraSpaces() {
        Puzzle p = puzzle(PuzzleType.CAESAR_CIPHER, "LE PIRATE EST DANS LE RESEAU");
        assertTrue(service.validate(p, "  le pirate   est dans le réseau "));
        assertFalse(service.validate(p, "le pirate est dans le serveur"));
    }

    @Test
    void forensicsRequiresExactAccount() {
        Puzzle p = puzzle(PuzzleType.DIGITAL_FORENSICS, "m.karim");
        assertTrue(service.validate(p, " M.Karim "));
        assertFalse(service.validate(p, "j.dupont"));
        assertFalse(service.validate(p, "m.karim j.dupont"));
    }

    @Test
    void xssNeedsVulnerabilityAndEscapingFix() {
        Puzzle p = puzzle(PuzzleType.XSS_ANALYSIS, "n/a");
        assertTrue(service.validate(p, "XSS avec échappement HTML"));
        assertTrue(service.validate(p, "Cross-Site Scripting - escape"));
        assertFalse(service.validate(p, "XSS"));
        assertFalse(service.validate(p, "échappement HTML"));
    }

    @Test
    void encodingHashAndPhishingMatchNormalizedSolution() {
        Puzzle enc = puzzle(PuzzleType.ENCODING_DECODE, "cyber-secret-2025");
        assertTrue(service.validate(enc, "  cyber-secret-2025 "));
        assertFalse(service.validate(enc, "wrong-secret"));

        Puzzle hash = puzzle(PuzzleType.HASH_CRACKING, "password");
        assertTrue(service.validate(hash, "PASSWORD"));
        assertFalse(service.validate(hash, "123456"));

        Puzzle phish = puzzle(PuzzleType.PHISHING_ANALYSIS, "verify-account-login.ru");
        assertTrue(service.validate(phish, "verify-account-login.ru"));
        assertTrue(service.validate(phish, "@verify-account-login.ru"));
        assertFalse(service.validate(phish, "banque-securite.fr"));
    }

    @Test
    void emptyOrNullAnswersAreRejected() {
        Puzzle p = puzzle(PuzzleType.DIGITAL_FORENSICS, "m.karim");
        assertFalse(service.validate(p, ""));
        assertFalse(service.validate(p, "   "));
        assertFalse(service.validate(p, null));
    }
}
