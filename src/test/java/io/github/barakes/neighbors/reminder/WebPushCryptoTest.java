package io.github.barakes.neighbors.reminder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.util.Arrays;
import java.util.Base64;

import org.junit.jupiter.api.Test;

class WebPushCryptoTest {

    private static byte[] base64url(String text) {
        return Base64.getUrlDecoder().decode(text);
    }

    /** The worked example in RFC 8291, section 5: the same keys and salt must give exactly the same bytes. */
    @Test
    void encryptsExactlyLikeTheExampleInTheStandard() {
        KeyPair messageKeys = new KeyPair(
                WebPushCrypto.decodePublic(base64url("BP4z9KsN6nGRTbVYI_c7VJSPQTBtkgcy27mlmlMoZIIgDll6e3vCYLocInmYWAmS6TlzAC8wEqKK6PBru3jl7A8")),
                WebPushCrypto.decodePrivate(base64url("yfWPiYE-n46HLnH0KqZOF1fJJU3MYrct3AELtAQ-oRw")));
        byte[] body = WebPushCrypto.encrypt(
                "When I grow up, I want to be a watermelon".getBytes(StandardCharsets.UTF_8),
                base64url("BCVxsr7N_eNgVRqvHtD0zTZsEc6-VV-JvLexhqUzORcxaOzi6-AYWXvTBHm4bjyPjs7Vd8pZGH6SRpkNtoIAiw4"),
                base64url("BTBZMqHH6r4Tts7J_aSIgg"),
                messageKeys,
                base64url("DGv6ra1nlYgDCS1FRnbzlw"));
        assertArrayEquals(base64url("DGv6ra1nlYgDCS1FRnbzlwAAEABBBP4z9KsN6nGRTbVYI_c7VJSPQTBtkgcy27mlmlMoZIIgDll6e3vCYLocInmYWAmS6TlzAC8wEqKK6PBru3jl7A_yl95bQpu6cVPTpK4Mqgkf1CXztLVBSt2Ks3oZwbuwXPXLWyouBWLVWGNWQexSgSxsj_Qulcy4a-fN"), body);
    }

    @Test
    void everyMessageGetsItsOwnKeysAndSalt() {
        KeyPair phone = WebPushCrypto.newKeyPair();
        byte[] phonePublic = WebPushCrypto.encodePublic((ECPublicKey) phone.getPublic());
        byte[] auth = new byte[16];
        byte[] text = "שכנים".getBytes(StandardCharsets.UTF_8);
        assertFalse(Arrays.equals(WebPushCrypto.encrypt(text, phonePublic, auth), WebPushCrypto.encrypt(text, phonePublic, auth)));
    }

    @Test
    void keysSurviveBeingWrittenAndReadBack() {
        KeyPair keys = WebPushCrypto.newKeyPair();
        byte[] publicBytes = WebPushCrypto.encodePublic((ECPublicKey) keys.getPublic());
        byte[] privateBytes = WebPushCrypto.encodePrivate((ECPrivateKey) keys.getPrivate());
        assertEquals(65, publicBytes.length);
        assertEquals(32, privateBytes.length);
        assertArrayEquals(publicBytes, WebPushCrypto.encodePublic(WebPushCrypto.decodePublic(publicBytes)));
        assertArrayEquals(privateBytes, WebPushCrypto.encodePrivate(WebPushCrypto.decodePrivate(privateBytes)));
    }

    @Test
    void refusesKeysOfTheWrongShape() {
        assertThrows(IllegalArgumentException.class, () -> WebPushCrypto.decodePublic(new byte[64]));
        assertThrows(IllegalArgumentException.class, () -> WebPushCrypto.decodePrivate(new byte[31]));
        byte[] notOnTheCurve = new byte[65];
        notOnTheCurve[0] = 4;
        notOnTheCurve[64] = 1;
        assertThrows(IllegalArgumentException.class, () -> WebPushCrypto.encrypt(new byte[1], notOnTheCurve, new byte[16]));
    }

    @Test
    void refusesALongMessage() {
        KeyPair phone = WebPushCrypto.newKeyPair();
        byte[] phonePublic = WebPushCrypto.encodePublic((ECPublicKey) phone.getPublic());
        assertThrows(IllegalArgumentException.class, () -> WebPushCrypto.encrypt(new byte[5000], phonePublic, new byte[16]));
    }
}
