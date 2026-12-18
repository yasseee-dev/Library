package net.yasseee.library.security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.Key;
import java.security.spec.KeySpec;

public class KeyFile {

    public static void save(Path path, byte[] key) throws IOException {
        if(key == null || key.length == 0) {
            throw new IllegalArgumentException("Key is null or empty");
        }
        path = path.toAbsolutePath();
        Path parent = path.getParent();
        Files.createDirectories(parent);
        Files.write(path, key, StandardOpenOption.CREATE_NEW);
    }

    public static byte[] load(Path path) throws IOException {
        return Files.readAllBytes(path);
    }

    public static byte[] serializeKey(SecretKey key) throws IOException {
        return key.getEncoded();
    }

    public static SecretKey deserializeKey(byte[] key, String algorithm) throws IOException {
        return new SecretKeySpec(key, algorithm);
    }

}
