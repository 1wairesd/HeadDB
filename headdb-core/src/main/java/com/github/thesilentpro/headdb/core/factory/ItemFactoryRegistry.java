package com.github.thesilentpro.headdb.core.factory;

import com.github.thesilentpro.headdb.core.HeadDB;
import com.github.thesilentpro.headdb.core.util.Compatibility;
import com.github.thesilentpro.headdb.api.model.Head;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class ItemFactoryRegistry {

    private static ItemFactory INSTANCE;
    private static HeadItemCache cache;

    public static ItemStack copyItem(Head head) {
        return cache.copy(head, get()::asItem);
    }

    public static void clearCache() {
        if (cache != null) {
            cache.clear();
        }
    }

    public static void init(HeadDB plugin) {
        if (INSTANCE != null) {
            throw new IllegalStateException("ItemFactory already initialized");
        }
        cache = new HeadItemCache(plugin.getConfig().getInt("itemCache.maxSize", 2048));
        if (Compatibility.IS_PAPER) {
            INSTANCE = new PaperItemFactory(plugin);
        } else {
            INSTANCE = new LegacyItemFactory(plugin);
        }
    }

    public static ItemFactory get() {
        if (INSTANCE == null) {
            throw new IllegalStateException("ItemFactory not initialized");
        }
        return INSTANCE;
    }

}
