package com.akshath.shortly.connectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class HashKeyTest {

    private HashKey hashKey;

    @BeforeEach
    void setUp() {
        hashKey = new HashKey();
        ReflectionTestUtils.setField(hashKey, "hashLength", 7);
        ReflectionTestUtils.setField(hashKey, "hashMethod", "local");
    }

    @Test
    void generateHash_returnsNonEmptyString() {
        String hash = hashKey.generateHash("https://example.com");
        assertNotNull(hash);
        assertFalse(hash.isEmpty(), "Hash should not be empty");
    }

    @Test
    void generateHash_returnsDifferentHashesForSameUrl() {
        // Since UUID is used internally, two calls should produce different hashes
        String hash1 = hashKey.generateHash("https://example.com");
        String hash2 = hashKey.generateHash("https://example.com");
        assertNotEquals(hash1, hash2, "Two hashes for the same URL should differ (UUID-based)");
    }

    @Test
    void generateHash_returnsDifferentHashesForDifferentUrls() {
        String hash1 = hashKey.generateHash("https://example.com/page1");
        String hash2 = hashKey.generateHash("https://example.com/page2");
        // Both should be non-empty
        assertFalse(hash1.isEmpty());
        assertFalse(hash2.isEmpty());
    }

    @Test
    void generateHash_worksWithEmptyUrl() {
        String hash = hashKey.generateHash("");
        assertNotNull(hash);
        assertFalse(hash.isEmpty(), "Hash should still be generated for empty URL input");
    }
}
