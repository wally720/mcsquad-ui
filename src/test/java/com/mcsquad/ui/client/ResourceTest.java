package com.mcsquad.ui.client;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ResourceTest {
    @Test
    void boundedCacheRetainsRecentlyUsedEntries() {
        var cache = Layers.<Integer>resourceCache();
        for (int i = 0; i < 32; i++) cache.put("entry" + i, i);
        cache.get("entry0");
        cache.put("extra", 32);
        assertEquals(32, cache.size());
        assertFalse(cache.containsKey("entry1"));
        assertTrue(cache.containsKey("entry0"));
    }
}
