package net.yasseee.library.security

import net.yasseee.library.security.KeyFile.Type
import net.yasseee.library.storage.StorageFile
import okio.Path
import okio.Path.Companion.toPath

object KeyFile {

    enum class Type {
        AES, CHA_CHA_20, RSA_PUBLIC, RSA_PRIVATE
    }

    @JvmStatic fun save(pathFromHome: Path, key: ByteArray) {
        val path = System.getProperty("user.home").toPath() / pathFromHome
        StorageFile.write(path, key)
    }

    @JvmStatic fun load(pathFromHome: Path): ByteArray {
        val path = System.getProperty("user.home").toPath() / pathFromHome
        return StorageFile.read(path)
    }

    @JvmStatic fun ByteArray.getKey(type: Type): BaseKey {
        return when (type) {
            Type.AES -> AES.resolveKey(this)
            Type.CHA_CHA_20 -> ChaCha20.resolveKey(this)
            Type.RSA_PUBLIC -> RSA.resolvePublicKey(this)
            Type.RSA_PRIVATE -> RSA.resolvePrivateKey(this)
        }
    }
}

