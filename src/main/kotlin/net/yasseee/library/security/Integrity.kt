package net.yasseee.library.security

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.HMAC
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlinx.coroutines.runBlocking

class Integrity(private val secret: ByteArray) {

    private val hmac = CryptographyProvider.Default.get(HMAC)
    private val key: HMAC.Key = runBlocking {
        hmac.keyDecoder(SHA256).decodeFromByteArray(
            HMAC.Key.Format.RAW, secret
        )
    }

    fun sign(message: String): String {
        return runBlocking {
            return@runBlocking key.signatureGenerator()
                .generateSignature(message.encodeToByteArray()).toHexString()
        }
    }

    fun verify(data: String, signature: String) = runBlocking {
        key.signatureVerifier().tryVerifySignature(
            data.encodeToByteArray(), signature.hexToByteArray()
        )
    }

}