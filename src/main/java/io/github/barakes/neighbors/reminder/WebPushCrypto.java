package io.github.barakes.neighbors.reminder;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPrivateKeySpec;
import java.security.spec.ECPublicKeySpec;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * The encryption every push message needs, with nothing but the JDK.
 * <p>
 * A push message goes through the phone maker's push service (Google, Apple, Mozilla), so it's encrypted
 * for the phone alone: the push service carries it but can't read it. This is RFC 8291 ("Message
 * Encryption for Web Push") on top of RFC 8188 ("aes128gcm"):
 * <ol>
 *   <li>a new key pair for every message, and an ECDH secret with the phone's public key (P-256);</li>
 *   <li>HKDF mixes in the phone's secret ("auth") and a random salt, giving a 16-byte key and a 12-byte nonce;</li>
 *   <li>AES-128-GCM encrypts the text, and a small header tells the phone the salt and the message's public key.</li>
 * </ol>
 * The test checks the result byte for byte against the example in RFC 8291.
 */
public final class WebPushCrypto {

    /** The curve every browser uses for push (P-256). */
    static final ECParameterSpec P256 = p256();

    private static final int RECORD_SIZE = 4096;
    private static final SecureRandom RANDOM = new SecureRandom();

    private WebPushCrypto() {
    }

    /** A new P-256 key pair: for a message, or (once) for the server's VAPID keys. */
    public static KeyPair newKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("P-256 is missing from this Java", e);
        }
    }

    /**
     * Encrypts a message for one phone.
     *
     * @param plaintext  the message (a few hundred bytes at most)
     * @param uaPublic   the phone's public key, 65 bytes ("p256dh" in the subscription)
     * @param authSecret the phone's secret, 16 bytes ("auth" in the subscription)
     * @return the request body to send to the push service
     */
    public static byte[] encrypt(byte[] plaintext, byte[] uaPublic, byte[] authSecret) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return encrypt(plaintext, uaPublic, authSecret, newKeyPair(), salt);
    }

    /** The same, with a given key pair and salt: only the test needs to choose them. */
    static byte[] encrypt(byte[] plaintext, byte[] uaPublic, byte[] authSecret, KeyPair messageKeys, byte[] salt) {
        if (plaintext.length + 17 > RECORD_SIZE) {
            throw new IllegalArgumentException("A push message must be small");
        }
        try {
            byte[] asPublic = encodePublic((ECPublicKey) messageKeys.getPublic());

            KeyAgreement agreement = KeyAgreement.getInstance("ECDH");
            agreement.init(messageKeys.getPrivate());
            agreement.doPhase(decodePublic(uaPublic), true);
            byte[] ecdhSecret = agreement.generateSecret();

            // RFC 8291, section 3.4: mix in the phone's secret.
            byte[] keyInfo = concat("WebPush: info".getBytes(StandardCharsets.US_ASCII), new byte[] {0}, uaPublic, asPublic);
            byte[] ikm = hkdf(authSecret, ecdhSecret, keyInfo, 32);

            // RFC 8188, section 2.2: the content key and the nonce.
            byte[] key = hkdf(salt, ikm, info("aes128gcm"), 16);
            byte[] nonce = hkdf(salt, ikm, info("nonce"), 12);

            // One record, the last one: the text, then the delimiter 0x02.
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
            byte[] encrypted = cipher.doFinal(concat(plaintext, new byte[] {2}));

            // The header: salt, record size, the length of the key id, and the key id (the message's public key).
            ByteBuffer body = ByteBuffer.allocate(16 + 4 + 1 + asPublic.length + encrypted.length);
            body.put(salt).putInt(RECORD_SIZE).put((byte) asPublic.length).put(asPublic).put(encrypted);
            return body.array();
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("Can't encrypt for this phone's keys", e);
        }
    }

    /** A public key as browsers write it: 0x04, then X and Y, 32 bytes each. */
    public static byte[] encodePublic(ECPublicKey key) {
        return concat(new byte[] {4}, unsigned32(key.getW().getAffineX()), unsigned32(key.getW().getAffineY()));
    }

    public static ECPublicKey decodePublic(byte[] bytes) {
        if (bytes.length != 65 || bytes[0] != 4) {
            throw new IllegalArgumentException("A P-256 public key is 65 bytes starting with 4");
        }
        BigInteger x = new BigInteger(1, Arrays.copyOfRange(bytes, 1, 33));
        BigInteger y = new BigInteger(1, Arrays.copyOfRange(bytes, 33, 65));
        try {
            return (ECPublicKey) KeyFactory.getInstance("EC").generatePublic(new ECPublicKeySpec(new ECPoint(x, y), P256));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("Not a point on P-256", e);
        }
    }

    /** A private key as the VAPID tools write it: just the 32-byte number. */
    public static byte[] encodePrivate(ECPrivateKey key) {
        return unsigned32(key.getS());
    }

    public static ECPrivateKey decodePrivate(byte[] bytes) {
        if (bytes.length != 32) {
            throw new IllegalArgumentException("A P-256 private key is 32 bytes");
        }
        try {
            return (ECPrivateKey) KeyFactory.getInstance("EC")
                    .generatePrivate(new ECPrivateKeySpec(new BigInteger(1, bytes), P256));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("Not a P-256 private key", e);
        }
    }

    // --- HKDF (RFC 5869) with HMAC-SHA-256; every output here is at most 32 bytes: one round is enough ---

    private static byte[] hkdf(byte[] salt, byte[] ikm, byte[] info, int length) throws GeneralSecurityException {
        byte[] prk = hmac(salt, ikm);
        return Arrays.copyOf(hmac(prk, concat(info, new byte[] {1})), length);
    }

    private static byte[] hmac(byte[] key, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }

    private static byte[] info(String type) {
        return concat(("Content-Encoding: " + type).getBytes(StandardCharsets.US_ASCII), new byte[] {0});
    }

    // --- Bytes ---

    /** A number as exactly 32 bytes: BigInteger may add a sign byte, or drop leading zeros. */
    private static byte[] unsigned32(BigInteger value) {
        byte[] bytes = value.toByteArray();
        byte[] result = new byte[32];
        int length = Math.min(bytes.length, 32);
        System.arraycopy(bytes, bytes.length - length, result, 32 - length, length);
        return result;
    }

    static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.writeBytes(part);
        }
        return out.toByteArray();
    }

    private static ECParameterSpec p256() {
        try {
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
            parameters.init(new ECGenParameterSpec("secp256r1"));
            return parameters.getParameterSpec(ECParameterSpec.class);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("P-256 is missing from this Java", e);
        }
    }
}
