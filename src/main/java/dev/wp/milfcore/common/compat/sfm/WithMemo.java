package dev.wp.milfcore.common.compat.sfm;

import ca.teamdman.sfm.common.resourcetype.ResourceType;
import ca.teamdman.sfml.ast.WithClause;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WithMemo {
    private static volatile int generation;

    static {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> generation++);
    }

    private final Map<Object, Boolean> results = new ConcurrentHashMap<>();
    private volatile int seen = generation;

    public <STACK> boolean matches(WithClause condition, ResourceType<STACK, ?, ?> type, STACK stack) {
        Object key = stack instanceof ItemStack item ? item.getItem() : stack instanceof FluidStack fluid ? fluid.getFluid() : null;
        if (key == null) return condition.matchesStack(type, stack);
        int current = generation;
        if (seen != current) {
            results.clear();
            seen = current;
        }
        Boolean cached = results.get(key);
        if (cached != null) return cached;
        boolean result = condition.matchesStack(type, stack);
        results.put(key, result);
        return result;
    }
}
