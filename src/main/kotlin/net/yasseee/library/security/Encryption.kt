@file:JvmName("Encryption")
package net.yasseee.library.security

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.ChaCha20Poly1305
import dev.whyoleg.cryptography.algorithms.RSA
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlinx.coroutines.runBlocking
import net.yasseee.library.security.AES.resolveKey
import kotlin.io.encoding.Base64

internal fun ByteArray.resolveAesKey(): AES.AesKey = resolveKey(this)
sealed interface Key {
    fun bytes(): ByteArray
}

object AES {

    sealed interface AesKey: Key
    private class CryptoAesKey(
        val key: AES.GCM.Key
    ): AesKey {
        override fun bytes() = runBlocking {
            key.encodeToByteArray(AES.Key.Format.RAW)
        }
    }

    private val algorithm = CryptographyProvider.Default.get(AES.GCM)


    @JvmStatic fun generateKey(): AesKey = runBlocking {
        CryptoAesKey(algorithm.keyGenerator().generateKey())
    }
    @JvmStatic fun resolveKey(key: ByteArray): AesKey = runBlocking {
        CryptoAesKey(algorithm.keyDecoder().decodeFromByteArray(AES.Key.Format.RAW, key))
    }

    @JvmStatic fun encrypt(msg: String, key: AesKey) = runBlocking {
        Base64.encode((key as CryptoAesKey).key.cipher().encrypt(msg.encodeToByteArray()))
    }
    @JvmStatic fun encrypt(msg: ByteArray, key: AesKey) = runBlocking {
        (key as CryptoAesKey).key.cipher().encrypt(msg)
    }

    @JvmStatic fun decrypt(base64Payload: String, key: AesKey) = runBlocking {
        (key as CryptoAesKey).key.cipher().decrypt(Base64.decode(base64Payload)).decodeToString()
    }
    @JvmStatic fun decrypt(payload: ByteArray, key: AesKey) = runBlocking {
        (key as CryptoAesKey).key.cipher().decrypt(payload)
    }

}

internal fun ByteArray.resolveChaCha20Key(): ChaCha20.ChaCha20Key = ChaCha20.resolveKey(this)
object ChaCha20 {

    sealed interface ChaCha20Key: Key
    private class CryptoChaCha20Key(
        val key: ChaCha20Poly1305.Key
    ): ChaCha20Key {
        override fun bytes() = runBlocking {
            key.encodeToByteArray(ChaCha20Poly1305.Key.Format.RAW)
        }
    }

    private val algorithm = CryptographyProvider.Default.get(ChaCha20Poly1305)

    @JvmStatic fun generateKey(): ChaCha20Key = runBlocking {
        CryptoChaCha20Key(algorithm.keyGenerator().generateKey())
    }
    @JvmStatic fun resolveKey(key: ByteArray): ChaCha20Key = runBlocking {
        CryptoChaCha20Key(algorithm.keyDecoder().decodeFromByteArray(ChaCha20Poly1305.Key.Format.RAW, key))
    }

    @JvmStatic fun encrypt(msg: String, key: ChaCha20Key) = runBlocking {
        Base64.encode((key as CryptoChaCha20Key).key.cipher().encrypt(msg.encodeToByteArray()))
    }
    @JvmStatic fun encrypt(bytes: ByteArray, key: ChaCha20Key) = runBlocking {
        (key as CryptoChaCha20Key).key.cipher().encrypt(bytes)
    }

    @JvmStatic fun decrypt(base64Payload: String, key: ChaCha20Key) = runBlocking {
        (key as CryptoChaCha20Key).key.cipher().decrypt(Base64.decode(base64Payload)).decodeToString()
    }
    @JvmStatic fun decrypt(payload: ByteArray, key: ChaCha20Key) = runBlocking {
        (key as CryptoChaCha20Key).key.cipher().decrypt(payload)
    }
}

internal fun ByteArray.resolvePublicKey() = net.yasseee.library.security.RSA.resolvePublicKey(this)
internal fun ByteArray.resolvePrivateKey() = net.yasseee.library.security.RSA.resolvePrivateKey(this)

object RSA {

    sealed interface PublicKey: Key
    private class CryptoPublicKey(
        val key: RSA.OAEP.PublicKey
    ): PublicKey {
        override fun bytes() = runBlocking {
            key.encodeToByteArray(RSA.PublicKey.Format.DER)
        }
    }

    sealed interface PrivateKey: Key
    private class CryptoPrivateKey(
        val key: RSA.OAEP.PrivateKey
    ): PrivateKey {
        override fun bytes() = runBlocking {
            key.encodeToByteArray(RSA.PrivateKey.Format.DER)
        }
    }

    sealed interface KeyPair {
        fun getPublicKey(): PublicKey
        fun getPrivateKey(): PrivateKey
    }
    private class CryptoKeyPair(
        val keys: RSA.OAEP.KeyPair
    ): KeyPair {
        override fun getPublicKey() = CryptoPublicKey(keys.publicKey)
        override fun getPrivateKey() = CryptoPrivateKey(keys.privateKey)
    }

    private val algorithm = CryptographyProvider.Default.get(RSA.OAEP)

    @JvmStatic fun generateKeyPair(): KeyPair = runBlocking {
        CryptoKeyPair(algorithm.keyPairGenerator().generateKey())
    }

    @JvmStatic fun resolvePublicKey(key: ByteArray): PublicKey = runBlocking {
        CryptoPublicKey(algorithm.publicKeyDecoder(SHA256)
            .decodeFromByteArray(RSA.PublicKey.Format.DER, key))
    }
    @JvmStatic fun resolvePrivateKey(key: ByteArray): PrivateKey = runBlocking {
        CryptoPrivateKey(algorithm.privateKeyDecoder(SHA256).decodeFromByteArray(RSA.PrivateKey.Format.DER, key))
    }

    @JvmStatic fun encrypt(msg: String, key: PublicKey) = runBlocking {
        Base64.encode((key as CryptoPublicKey).key.encryptor().encrypt(msg.encodeToByteArray()))
    }
    @JvmStatic fun encrypt(bytes: ByteArray, key: PublicKey) = runBlocking {
        (key as CryptoPublicKey).key.encryptor().encrypt(bytes)
    }

    @JvmStatic fun decrypt(base64Payload: String, key: PrivateKey) = runBlocking {
        (key as CryptoPrivateKey).key.decryptor().decrypt(Base64.decode(base64Payload)).decodeToString()
    }
    @JvmStatic fun decrypt(payload: ByteArray, key: PrivateKey) = runBlocking {
        (key as CryptoPrivateKey).key.decryptor().decrypt(payload)
    }
}