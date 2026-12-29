package com.github.thesilentpro.headdb.core.menu.gui;

import com.github.thesilentpro.headdb.api.model.Head;

import java.util.List;

/** A catalog snapshot, never a collection of inventories or player sessions. */
final class HeadPages {
    private final List<Head> heads;
    private final int pageSize;
    private final int count;

    HeadPages(List<Head> heads, int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("No free head slots in category menu");
        }
        this.heads = List.copyOf(heads);
        this.pageSize = pageSize;
        count = Math.max(1, Math.ceilDiv(heads.size(), pageSize));
    }

    int count() {
        return count;
    }

    int clamp(int requested) {
        return Math.clamp(requested, 0, count - 1);
    }

    List<Head> at(int index) {
        int start = clamp(index) * pageSize;
        return heads.subList(start, Math.min(start + pageSize, heads.size()));
    }
}
