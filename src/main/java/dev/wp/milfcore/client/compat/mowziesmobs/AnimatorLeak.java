package dev.wp.milfcore.client.compat.mowziesmobs;

import com.bobmowzie.mowziesmobs.client.model.tools.MMModelAnimator;
import dev.wp.milfcore.mixin.client.mowziesmobs.MMModelAnimatorAccessor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public final class AnimatorLeak {
    private static final Set<MMModelAnimator> ANIMATORS = Collections.newSetFromMap(new WeakHashMap<>());

    private AnimatorLeak() {
    }

    public static void register(MMModelAnimator animator) {
        synchronized (ANIMATORS) {
            ANIMATORS.add(animator);
        }
    }

    public static void clear() {
        List<MMModelAnimator> snapshot;
        synchronized (ANIMATORS) {
            snapshot = new ArrayList<>(ANIMATORS);
        }
        for (MMModelAnimator animator : snapshot) {
            ((MMModelAnimatorAccessor) animator).milf$setEntity(null);
        }
    }
}
