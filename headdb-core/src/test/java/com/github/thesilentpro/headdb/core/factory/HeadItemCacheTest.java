package com.github.thesilentpro.headdb.core.factory;

import com.github.thesilentpro.headdb.api.model.Head;
import com.github.thesilentpro.headdb.implementation.model.BaseHead;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HeadItemCacheTest {
    private int creations;
    private final Function<Head, ItemStack> factory = head -> {
        creations++;
        ItemStack prototype = mock(ItemStack.class);
        when(prototype.clone()).thenAnswer(call -> mock(ItemStack.class));
        return prototype;
    };

    private Head head(int id) {
        return new BaseHead(id, "name", "texture", "category", List.of());
    }

    @Test
    void clonesAndEvictsLeastRecentlyViewed() {
        var cache = new HeadItemCache(2);
        Head a = head(1), b = head(2), c = head(3);
        var first = cache.copy(a, factory);
        cache.copy(b, factory);
        assertNotSame(first, cache.copy(a, factory));
        cache.copy(c, factory);
        cache.copy(a, factory);
        assertEquals(3, creations);
        cache.copy(b, factory);
        assertEquals(4, creations);
    }

    @Test
    void neverReusesAnOldCatalogEntry() {
        var cache = new HeadItemCache(2);
        Head replacement = head(1);
        cache.copy(head(1), factory);
        cache.copy(replacement, factory);
        cache.clear();
        cache.copy(replacement, factory);
        assertEquals(3, creations);
    }

    @Test
    void zeroDisablesCaching() {
        var cache = new HeadItemCache(0);
        Head a = head(1);
        cache.copy(a, factory);
        cache.copy(a, factory);
        assertEquals(2, creations);
    }
}
