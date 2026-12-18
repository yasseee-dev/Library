import com.squareup.moshi.Types;
import net.yasseee.library.math.Point;
import net.yasseee.library.security.KeyFile;
import net.yasseee.library.storage.EncryptedRepository;
import net.yasseee.library.storage.Repo;
import net.yasseee.library.storage.Repository;
import net.yasseee.library.storage.SecureRepository;
import net.yasseee.library.security.Security;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.util.Registry;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.EncodedKeySpec;
import java.util.List;
import java.util.Random;

import static net.yasseee.library.cli.StylizedTerminal.*;
import static net.yasseee.library.security.Encryption.RSA;

public class Test {

    static final Security S = new Security();

    static final byte[] KEY;
    static {
        try {
            KEY = S.generateSaltFromSeed("1234".getBytes(StandardCharsets.UTF_8), "");
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    static final EncryptedRepository<String> REPO = new EncryptedRepository.Builder()
            .setDirectory("data/encrypted")
            .setType(String.class)
            .setKey(KEY)
            .build();

    void main(String[] args) throws Exception {
        String msg = "Hello from AES-GCM + EncryptedRepository...!";
        println(REPO.load("string").orElse("err"));
    }

}
