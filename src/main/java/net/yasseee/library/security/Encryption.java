package net.yasseee.library.security;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

public class Encryption {

    public static class AES {

        private static final String ALGORITHM = "AES/GCM/NoPadding";
        private static final int KEY_SIZE = 256;
        private static final int IV_LENGTH = 12;
        private static final int TAG_LENGTH = 128;

        public static SecretKey generateKey() throws NoSuchAlgorithmException {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(KEY_SIZE);
            return keyGenerator.generateKey();
        }

        public static String encrypt(String plaintext, SecretKey key) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] cipherText = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherText.length);
            buffer.put(iv);
            buffer.put(cipherText);
            return Base64.getEncoder().encodeToString(buffer.array());
        }

        public static String decrypt(String base64Payload, SecretKey key) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            byte[] decoded = Base64.getDecoder().decode(base64Payload);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);
            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] plaintext = cipher.doFinal(cipherText);

            return new String(plaintext, StandardCharsets.UTF_8);
        }
    }

    public static class ChaCha20 {

        private static final String ALGORITHM = "ChaCha20-Poly1305";
        private static final int KEY_SIZE = 256;
        private static final int NONCE_LENGTH = 12;

        public static SecretKey generateKey() throws NoSuchAlgorithmException {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("ChaCha20");
            keyGenerator.init(KEY_SIZE);
            return keyGenerator.generateKey();
        }

        public static String encrypt(String plaintext, SecretKey key) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            byte[] nonce = new byte[NONCE_LENGTH];
            new SecureRandom().nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(nonce));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(nonce.length + ciphertext.length);
            buffer.put(nonce);
            buffer.put(ciphertext);
            return Base64.getEncoder().encodeToString(buffer.array());
        }

        public static String decrypt(String base64Payload, SecretKey key) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            byte[] decoded = Base64.getDecoder().decode(base64Payload);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] nonce = new byte[NONCE_LENGTH];
            buffer.get(nonce);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(nonce));
            byte[] plaintext = cipher.doFinal(ciphertext);

            return new String(plaintext, StandardCharsets.UTF_8);
        }
    }

    public static class RSA {
        private static final String ALGORITHM = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
        private static final int KEY_SIZE = 3072; // 2048 or 4096 bits

        // Explicitly specify SHA-256 for both the main hash and MGF1
        private static final OAEPParameterSpec OAEP_PARAMS = new OAEPParameterSpec(
                "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT
        );

        public static KeyPair generateKeyPair() throws NoSuchAlgorithmException {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(KEY_SIZE);
            return keyGen.generateKeyPair();
        }

        public static String encrypt(String plaintext, PublicKey publicKey) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey, OAEP_PARAMS);
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ciphertext);
        }

        public static String decrypt(String base64Ciphertext, PrivateKey privateKey) throws
                NoSuchPaddingException, NoSuchAlgorithmException,
                InvalidAlgorithmParameterException, InvalidKeyException,
                IllegalBlockSizeException, BadPaddingException {
            byte[] decoded = Base64.getDecoder().decode(base64Ciphertext);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, privateKey, OAEP_PARAMS);
            byte[] plaintext = cipher.doFinal(decoded);
            return new String(plaintext, StandardCharsets.UTF_8);
        }
    }
}
