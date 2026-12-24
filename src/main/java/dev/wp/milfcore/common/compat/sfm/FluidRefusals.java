package dev.wp.milfcore.common.compat.sfm;

import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class FluidRefusals {
    private static final ThreadLocal<Map<Object, List<FluidStack>>> REFUSED = ThreadLocal.withInitial(IdentityHashMap::new);

    private FluidRefusals() {
    }

    public static void clear() {
        REFUSED.get().clear();
    }

    public static void forget(Object handler) {
        REFUSED.get().remove(handler);
    }

    public static boolean refused(Object handler, FluidStack stack) {
        List<FluidStack> list = REFUSED.get().get(handler);
        if (list == null) return false;
        for (FluidStack refused : list) if (FluidStack.isSameFluidSameComponents(refused, stack)) return true;
        return false;
    }

    public static void remember(Object handler, FluidStack stack) {
        REFUSED.get().computeIfAbsent(handler, key -> new ArrayList<>(2)).add(stack.copy());
    }
}
