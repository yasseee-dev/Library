package net.yasseee.library.storage.core;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import net.yasseee.library.storage.StorageFile;
import okio.Path;
import org.jetbrains.annotations.NotNull;

public class StorageUtils {

    @NotNull
    public static Path createDir(String directory) {
        Path dirPath = Path.get(directory);
        StorageFile.createDir(dirPath);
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
        Path resolved = path.resolve(id + ".json").normalized();
        if(!StorageFile.startsWith(resolved, path)) {
            throw new IllegalArgumentException("Invalid key: " + id);
        }
        return resolved;
    }
}
