package io.github.barakes.neighbors.reminder;

import java.security.KeyPair;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.util.Base64;

/**
 * Run once (right-click, Run) to make the server's VAPID keys. The output goes only to your own console:
 * copy the two values into the environment variables, in IntelliJ and in Render, and into a password manager.
 * <p>
 * Never commit them. If the private key leaks, make new keys: every phone will simply need to ask for reminders again.
 */
public final class VapidKeyGenerator {

    private VapidKeyGenerator() {
    }

    public static void main(String[] args) {
        KeyPair keys = WebPushCrypto.newKeyPair();
        Base64.Encoder base64url = Base64.getUrlEncoder().withoutPadding();
        System.out.println("VAPID_PUBLIC_KEY=" + base64url.encodeToString(WebPushCrypto.encodePublic((ECPublicKey) keys.getPublic())));
        System.out.println("VAPID_PRIVATE_KEY=" + base64url.encodeToString(WebPushCrypto.encodePrivate((ECPrivateKey) keys.getPrivate())));
    }
}
