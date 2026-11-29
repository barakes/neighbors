package io.github.barakes.neighbors.reminder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.time.Instant;
import java.util.Base64;

/**
 * VAPID (RFC 8292): how the server proves to a push service that it's the same server the phone agreed to.
 * <p>
 * The phone subscribed with the server's public key. Every push carries a short token (a JWT) signed with the
 * matching private key, so nobody else can send to that phone even if they learn its address.
 * The keys come from environment variables; {@link VapidKeyGenerator} makes them once.
 */
public final class Vapid {

    private static final Base64.Encoder BASE64URL = Base64.getUrlEncoder().withoutPadding();

    private final ECPublicKey publicKey;
    private final ECPrivateKey privateKey;
    private final String subject;

    /**
     * @param publicKeyBase64url  65 bytes, base64url (VAPID_PUBLIC_KEY)
     * @param privateKeyBase64url 32 bytes, base64url (VAPID_PRIVATE_KEY)
     * @param subject             how the push service can reach whoever runs the server: a mailto: or https: address
     */
    public Vapid(String publicKeyBase64url, String privateKeyBase64url, String subject) {
        this.publicKey = WebPushCrypto.decodePublic(Base64.getUrlDecoder().decode(publicKeyBase64url));
        this.privateKey = WebPushCrypto.decodePrivate(Base64.getUrlDecoder().decode(privateKeyBase64url));
        if (subject == null || !(subject.startsWith("mailto:") || subject.startsWith("https://"))) {
            throw new IllegalArgumentException("The VAPID subject must start with mailto: or https://");
        }
        this.subject = subject;
        checkTheyMatch();
    }

    /** Two keys pasted from different runs would sign tokens no push service accepts: better to know at start. */
    private void checkTheyMatch() {
        try {
            byte[] test = "do these keys belong together?".getBytes(StandardCharsets.US_ASCII);
            Signature signer = Signature.getInstance("SHA256withECDSAinP1363Format");
            signer.initSign(privateKey);
            signer.update(test);
            Signature verifier = Signature.getInstance("SHA256withECDSAinP1363Format");
            verifier.initVerify(publicKey);
            verifier.update(test);
            if (!verifier.verify(signer.sign())) {
                throw new IllegalArgumentException("VAPID_PUBLIC_KEY and VAPID_PRIVATE_KEY are not a pair");
            }
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Can't check the VAPID keys", e);
        }
    }

    /** The public key for the page, which hands it to the browser when subscribing. */
    public String publicKey() {
        return BASE64URL.encodeToString(WebPushCrypto.encodePublic(publicKey));
    }

    /** The Authorization header for a push to this endpoint, valid for 12 hours. */
    public String authorization(URI endpoint, Instant now) {
        String audience = endpoint.getScheme() + "://" + endpoint.getHost()
                + (endpoint.getPort() == -1 ? "" : ":" + endpoint.getPort());
        String header = "{\"typ\":\"JWT\",\"alg\":\"ES256\"}";
        String claims = "{\"aud\":\"" + audience + "\",\"exp\":" + now.plusSeconds(12 * 3600).getEpochSecond()
                + ",\"sub\":\"" + subject + "\"}";
        String unsigned = encode(header) + "." + encode(claims);
        try {
            // ES256 wants the signature as two 32-byte numbers side by side ("P1363"), not the DER form Java uses by default.
            Signature signer = Signature.getInstance("SHA256withECDSAinP1363Format");
            signer.initSign(privateKey);
            signer.update(unsigned.getBytes(StandardCharsets.US_ASCII));
            String token = unsigned + "." + BASE64URL.encodeToString(signer.sign());
            return "vapid t=" + token + ", k=" + publicKey();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Can't sign the VAPID token", e);
        }
    }

    private static String encode(String json) {
        return BASE64URL.encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
