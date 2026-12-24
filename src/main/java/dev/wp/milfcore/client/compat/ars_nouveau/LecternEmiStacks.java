package dev.wp.milfcore.client.compat.ars_nouveau;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.search.EmiSearch;
import dev.wp.milfcore.client.feature.creative.CreativeTabBuildMemo;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public final class LecternEmiStacks {
    private static final Cache<Key, EmiStack> UNINDEXED = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).maximumSize(20000L).build();
    private static final Map<Key, EmiStack> INDEXED = new HashMap<>();
    private static Set<EmiStack> index;
    private static int generation = -1;

    private LecternEmiStacks() {
    }

    public static void refresh() {
        Set<EmiStack> baked = EmiSearch.bakedStacks;
        int current = CreativeTabBuildMemo.generation();
        if (baked == index && current == generation) return;
        index = baked;
        generation = current;
        UNINDEXED.invalidateAll();
        INDEXED.clear();
        for (EmiStack stack : baked) INDEXED.putIfAbsent(new Key(stack.getKey(), stack.getComponentChanges()), stack);
    }

    public static EmiStack of(ItemStack stack) {
        Key key = new Key(stack.getItem(), stack.getComponentsPatch());
        EmiStack indexed = INDEXED.get(key);
        if (indexed != null) return indexed;
        return UNINDEXED.asMap().computeIfAbsent(key, unused -> new CachedTooltipStack(stack));
    }

    private record Key(Object item, DataComponentPatch components) {
    }

    private static final class CachedTooltipStack extends ItemEmiStack {
        private List<Component> tooltip;

        private CachedTooltipStack(ItemStack stack) {
            super(stack.getItem(), stack.getComponentsPatch(), 1L);
        }

        @Override
        public List<Component> getTooltipText() {
            if (this.tooltip == null) this.tooltip = super.getTooltipText();
            return this.tooltip;
        }
    }
}
