package dev.wp.milfcore.client.compat.simplyswords;

import dev.wp.milfcore.mixin.client.simplyswords.IonboundBeamClientStateAccessor;

public final class IonboundBeamLeak {
    private IonboundBeamLeak() {
    }

    public static void clear() {
        IonboundBeamClientStateAccessor.milf$setActiveWorld(null);
    }
}
