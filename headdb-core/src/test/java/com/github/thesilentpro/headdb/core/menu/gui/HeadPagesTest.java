package com.github.thesilentpro.headdb.core.menu.gui;

import com.github.thesilentpro.headdb.api.model.Head;
import com.github.thesilentpro.headdb.implementation.model.BaseHead;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class HeadPagesTest {
    @Test
    void pagesCoverCatalogExactlyOnceWithoutCreatingItems() {
        // No Bukkit server or item factory is initialized during this test.
        List<Head> heads = IntStream.range(0, 86248)
                .<Head>mapToObj(i -> new BaseHead(i, "name", "texture", "category", List.of()))
                .toList();
        var pages = new HeadPages(heads, 36);
        assertEquals(2396, pages.count());
        assertEquals(36, pages.at(-1).size());
        assertEquals(28, pages.at(Integer.MAX_VALUE).size());
        assertEquals(heads, IntStream.range(0, pages.count()).boxed()
                .flatMap(index -> pages.at(index).stream()).toList());
        assertEquals(1, new HeadPages(heads.subList(0, 36), 36).count());
    }

    @Test
    void handlesEmptyCategoriesAndRejectsImpossibleLayouts() {
        var empty = new HeadPages(List.of(), 36);
        assertEquals(1, empty.count());
        assertTrue(empty.at(10).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new HeadPages(List.of(), 0));
    }
}
