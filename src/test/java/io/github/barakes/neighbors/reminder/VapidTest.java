package io.github.barakes.neighbors.reminder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.Test;

class VapidTest {

    private final KeyPair keys = WebPushCrypto.newKeyPair();
    private final String publicKey = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(WebPushCrypto.encodePublic((ECPublicKey) keys.getPublic()));
    private final String privateKey = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(WebPushCrypto.encodePrivate((ECPrivateKey) keys.getPrivate()));

    @Test
    void theTokenIsSignedWithTheServersKeyAndNamesThePushService() throws Exception {
        Vapid vapid = new Vapid(publicKey, privateKey, "https://small-steps-elsi.onrender.com");
        Instant now = Instant.parse("2026-11-29T10:00:00Z");
        String header = vapid.authorization(URI.create("https://fcm.googleapis.com/fcm/send/abc123"), now);

        assertTrue(header.startsWith("vapid t="));
        assertTrue(header.endsWith(", k=" + publicKey));
        String[] token = header.substring("vapid t=".length(), header.indexOf(", k=")).split("\\.");
        assertEquals(3, token.length);

        String claims = new String(Base64.getUrlDecoder().decode(token[1]), StandardCharsets.UTF_8);
        assertTrue(claims.contains("\"aud\":\"https://fcm.googleapis.com\""));
        assertTrue(claims.contains("\"exp\":" + now.plusSeconds(12 * 3600).getEpochSecond()));
        assertTrue(claims.contains("\"sub\":\"https://small-steps-elsi.onrender.com\""));

        Signature verifier = Signature.getInstance("SHA256withECDSAinP1363Format");
        verifier.initVerify(keys.getPublic());
        verifier.update((token[0] + "." + token[1]).getBytes(StandardCharsets.US_ASCII));
        assertTrue(verifier.verify(Base64.getUrlDecoder().decode(token[2])));
    }

    @Test
    void handsThePageThePublicKey() {
        assertEquals(publicKey, new Vapid(publicKey, privateKey, "mailto:someone@example.com").publicKey());
    }

    @Test
    void keysFromTwoDifferentPairsAreRefusedAtStart() {
        String otherPrivate = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(WebPushCrypto.encodePrivate((ECPrivateKey) WebPushCrypto.newKeyPair().getPrivate()));
        assertThrows(IllegalArgumentException.class, () -> new Vapid(publicKey, otherPrivate, "https://example.com"));
    }

    @Test
    void theSubjectMustBeAnAddress() {
        assertThrows(IllegalArgumentException.class, () -> new Vapid(publicKey, privateKey, "me"));
        assertThrows(IllegalArgumentException.class, () -> new Vapid(publicKey, privateKey, null));
    }
}
