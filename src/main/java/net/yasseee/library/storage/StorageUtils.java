package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class StorageUtils {

    @NotNull
    public static Path createDir(String directory) {
        Path dirPath = Paths.get(directory);
        try {
            if(!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot create storage directory. " + e);
        }
        return dirPath;
    }

    public static void resolveAdapters(Moshi.Builder builder, Object[] adapters) {
        if(adapters != null) {
            for (Object adapter : adapters) {
                if(adapter instanceof JsonAdapter.Factory factory) {
                    builder.add(factory);
                } else if(adapter instanceof JsonAdapter<?>) {
                    throw new IllegalArgumentException(
                            "Raw JsonAdapter cannot be registered without a Type. " +
                                    "Wrap it in a JsonAdapter.Factory");
                } else {
                    builder.add(adapter);
                }
            }
        }
    }

    public static Path resolve(Path path, String id) {
        Path resolved = path.resolve(id + ".json").normalize();
        if(!resolved.startsWith(path.normalize())) {
            throw new IllegalArgumentException("Invalid key: " + id);
        }
        return resolved;
    }
}
