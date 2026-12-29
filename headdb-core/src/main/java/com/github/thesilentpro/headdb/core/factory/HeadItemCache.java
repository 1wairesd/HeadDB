package com.github.thesilentpro.headdb.core.factory;

import com.github.thesilentpro.headdb.api.model.Head;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.function.Function;

/** One prototype per recently viewed head. Never expose a mutable prototype to callers. */
final class HeadItemCache {
    private record Entry(Head head, ItemStack prototype) {}

    private final int limit;
    private final LinkedHashMap<Integer, Entry> items = new LinkedHashMap<>(16, 0.75f, true);

    HeadItemCache(int limit) {
        this.limit = Math.max(0, limit);
    }

    synchronized ItemStack copy(Head head, Function<Head, ItemStack> factory) {
        if (limit == 0) {
            return factory.apply(head).clone();
        }

        Entry entry = items.get(head.getId());
        // BaseHead.equals compares only IDs. An updated catalog can reuse an ID.
        if (entry == null || entry.head() != head) {
            entry = new Entry(head, factory.apply(head));
            items.put(head.getId(), entry);
            if (items.size() > limit) {
                items.pollFirstEntry();
            }
        }
        return entry.prototype().clone();
    }

    synchronized void clear() {
        items.clear();
    }
}
