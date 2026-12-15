package com.yodgorbek.offlinespeech.data.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

class Sha256VerifierTest {

    // Standard SHA-256 test vector for the input "abc".
    private val abcDigest = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    @Test
    fun hexDigest_matchesKnownVector() {
        assertEquals(abcDigest, Sha256Verifier.hexDigest(ByteArrayInputStream("abc".toByteArray())))
    }

    @Test
    fun matches_acceptsCorrectHash_caseInsensitive() {
        assertTrue(Sha256Verifier.matches(ByteArrayInputStream("abc".toByteArray()), abcDigest.uppercase()))
    }

    @Test
    fun matches_rejectsWrongHash() {
        val wrong = "0".repeat(64)
        assertFalse(Sha256Verifier.matches(ByteArrayInputStream("abc".toByteArray()), wrong))
    }

    @Test
    fun matches_rejectsEmptyOrMalformedExpectedHash() {
        assertFalse(Sha256Verifier.matches(ByteArrayInputStream("abc".toByteArray()), ""))
        assertFalse(Sha256Verifier.matches(ByteArrayInputStream("abc".toByteArray()), "not-a-hash"))
    }
}
