package net.yasseee.library.security

import dev.whyoleg.cryptography.BinarySize.Companion.bytes
import dev.whyoleg.cryptography.CryptographyAlgorithmId
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.*
import dev.whyoleg.cryptography.random.CryptographyRandom
import kotlinx.coroutines.runBlocking
import kotlinx.io.bytestring.ByteString
import kotlin.random.nextUInt

import net.yasseee.library.util.Registry

class Security {

    companion object {
        val ALG = Registry<CryptographyAlgorithmId<Digest>>()
        init {
            ALG.register("SHA_256", SHA256)
            ALG.register("SHA_384", SHA384)
            ALG.register("SHA_512", SHA512)
            ALG.register("SHA3_256", SHA3_256)
            ALG.register("SHA3_384", SHA3_384)
            ALG.register("SHA3_512", SHA3_512)
        }
    }

    enum class Algorithm {
        SHA_256, SHA_384, SHA_512,
        SHA3_256, SHA3_384, SHA3_512,
    }

    private val random = CryptographyRandom
    private val ids = ArrayList<String>()
    private val hexIds = ArrayList<String>()

    fun hash(data: String, algorithm: Algorithm): String {
        val hasher = CryptographyProvider.Default
            .get(ALG.get(algorithm.name)).hasher()
        return runBlocking { hasher.hash(data.encodeToByteArray()).toHexString() }
    }

    fun generateSalt(size: Int = 16): ByteArray {
        val salt = ByteArray(size)
        random.nextBytes(salt)
        return salt
    }
    fun deriveKeyWithPbkdf2(password: String, salt: ByteArray = random.nextBytes(16),
                            iterations: Int = 600_000, ): ByteArray {
        val provider = CryptographyProvider.Default
        val secretKeyDerivation = provider.get(PBKDF2).secretDerivation(
            digest = SHA256,
            iterations = iterations,
            outputSize = 32.bytes,
            salt = ByteString(salt)
        )
        val derivedSecret: ByteString =
            secretKeyDerivation.deriveSecretBlocking(password.encodeToByteArray())
        return derivedSecret.toByteArray()
    }

    fun random(): UInt {
        return random.nextUInt()
    }

    fun randomHex(byteCount: Int): String {
        val bytes = ByteArray(byteCount)
        random.nextBytes(bytes)
        val hex = bytes.toHexString()
        if(hexIds.contains(hex)) {
            return randomHex(byteCount)
        } else {
            hexIds.add(hex)
            return hex
        }
    }

    fun genId(): String {
        val id = random()
        if(id > 99999999u) {
            return genId()
        } else {
            ids.add(id.toString())
            return random().toString()
        }
    }


}