package net.yasseee.library.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

public class Security {

    public enum Algorithm {
        SHA_256,
        SHA_384,
        SHA_512,
        SHA3_256,
        SHA3_382,
        SHA3_512
        ;

        @Override
        public String toString() {
            return this.name().replace("_", "-");
        }
    }

    private final SecureRandom random = new SecureRandom();
    public final List<String> ids = new ArrayList<>();
    public final List<String> hexIds = new ArrayList<>();

    public Security() {}

    public String hash(String s, Algorithm algorithm) {
        if (algorithm == null) return hash(s);
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm.toString());
            byte[] hashBytes = digest.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Critical error: " + algorithm + " not available", e);
        }
    }
    public String hash(String s) {
        return hash(s, Algorithm.SHA_256);
    }

    public byte[] generateSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    public byte[] generateSaltFromSeed(byte[] seed, String context) throws
            NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(seed, "HmacSHA256"));
        byte[] fullHash = mac.doFinal(context.getBytes(StandardCharsets.UTF_8));
        return Arrays.copyOf(fullHash, 16);
    }

    public String generateRandom() {
        StringBuilder number = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            number.append(random.nextInt(10)); // Generates a digit between 0 and 9
        }
        return number.toString();
    }

    public String generateRandomHex(int byteCount) {
        byte[] bytes = new byte[byteCount];
        random.nextBytes(bytes);
        String hex = HexFormat.of().formatHex(bytes);
        if(hexIds.contains(hex)) {
            return generateRandomHex(byteCount);
        } else {
            hexIds.add(hex);
            return hex;
        }
    }

    public String generateId() {
        String id = generateRandom();
        if(ids.contains(id)) {
            return generateId();
        } else {
            ids.add(id);
            return id;
        }
    }

}
