package net.yasseee.library.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

public class Integrity {

    private final SecretKeySpec key;

    public Integrity(byte[] secret) {
        this.key = new SecretKeySpec(secret, "AES");
    }

    public String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            byte[] sign =  mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(sign);
        } catch(GeneralSecurityException e) {
            throw new IllegalStateException("Critical error: HMAC-SHA256 not available", e);
        }
    }

    public boolean verify(String data, String signature) {
        return MessageDigest.isEqual(
                sign(data).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8)
        );
    }
}
