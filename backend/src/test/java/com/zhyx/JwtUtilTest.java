package com.zhyx;

import com.zhyx.security.JwtUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String VALID_SECRET = "test-secret-key-that-is-at-least-32-characters-long-for-hs256";
    private static final String SHORT_SECRET = "too-short";

    @Test
    void validKey_constructsSuccessfully() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        assertNotNull(util);
    }

    @Test
    void shortKey_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new JwtUtil(SHORT_SECRET, 3600000L));
    }

    @Test
    void nullSecret_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new JwtUtil(null, 3600000L));
    }

    @Test
    void generateToken_returnsThreePartJwt() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        String token = util.generateToken("u1", "admin", "管理员", null);
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void parseToken_containsCorrectClaims() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        String token = util.generateToken("u1", "admin", "管理员", "box001");
        var claims = util.parseToken(token);
        assertEquals("u1", claims.get("userId"));
        assertEquals("admin", claims.get("account"));
        assertEquals("管理员", claims.get("role"));
        assertEquals("box001", claims.get("boxId"));
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        String token = util.generateToken("u1", "admin", "管理员", null);
        assertTrue(util.validateToken(token));
    }

    @Test
    void validateToken_invalidString_returnsFalse() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        assertFalse(util.validateToken("invalid.jwt.string"));
    }

    @Test
    void validateToken_expiredToken_returnsFalse() {
        JwtUtil util = new JwtUtil(VALID_SECRET, -1000L);
        String token = util.generateToken("u1", "admin", "管理员", null);
        assertFalse(util.validateToken(token));
    }

    @Test
    void validateToken_wrongSignature_returnsFalse() {
        JwtUtil util1 = new JwtUtil(VALID_SECRET, 3600000L);
        JwtUtil util2 = new JwtUtil("a-different-secret-key-that-is-also-32-chars-len!!", 3600000L);
        String token = util1.generateToken("u1", "admin", "管理员", null);
        assertFalse(util2.validateToken(token));
    }

    @Test
    void generateToken_includesExpiration() {
        JwtUtil util = new JwtUtil(VALID_SECRET, 3600000L);
        String token = util.generateToken("u1", "admin", "管理员", null);
        assertNotNull(util.parseToken(token).getExpiration());
    }
}
