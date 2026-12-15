package com.yodgorbek.offlinespeech.data.model

import java.io.InputStream
import java.security.MessageDigest

/**
 * Computes and compares SHA-256 digests. Used to check downloaded model files against a trusted hash.
 * An empty or malformed expected hash always fails, so an unset checksum blocks model use.
 */
object Sha256Verifier {

    private const val HEX_LENGTH = 64

    fun hexDigest(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun matches(input: InputStream, expectedHex: String): Boolean {
        if (expectedHex.length != HEX_LENGTH || !expectedHex.all { it in HEX_CHARS }) return false
        return hexDigest(input).equals(expectedHex, ignoreCase = true)
    }

    private const val DEFAULT_BUFFER_SIZE = 8192
    private const val HEX_CHARS = "0123456789abcdefABCDEF"
}
