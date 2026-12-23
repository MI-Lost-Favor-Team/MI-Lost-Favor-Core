package dev.wp.milfcore.mixin.client.simplyswords;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.multiplayer.ClientLevel;
import net.sweenus.simplyswords.client.IonboundBeamClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition("simplyswords"))
@Mixin(value = IonboundBeamClientState.class, remap = false)
public interface IonboundBeamClientStateAccessor {
    @Accessor(value = "activeWorld", remap = false)
    static void milf$setActiveWorld(ClientLevel level) {
        throw new AssertionError();
    }
}
