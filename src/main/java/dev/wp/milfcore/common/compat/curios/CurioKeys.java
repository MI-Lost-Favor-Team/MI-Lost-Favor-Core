package dev.wp.milfcore.common.compat.curios;

import net.minecraft.world.item.Item;
import top.theillusivec4.curios.Curios;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CurioKeys {
    private static final Map<Item, String> KEYS = new ConcurrentHashMap<>();

    private CurioKeys() {
    }

    public static String of(Item item) {
        String key = KEYS.get(item);
        if (key == null) {
            key = Curios.itemCacheKey(item.getDefaultInstance());
            KEYS.put(item, key);
        }
        return key;
    }
}
