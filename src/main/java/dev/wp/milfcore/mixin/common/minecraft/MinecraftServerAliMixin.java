package dev.wp.milfcore.mixin.common.minecraft;

import dev.wp.milfcore.common.compat.ali.AliAsyncRead;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

@Restriction(require = @Condition("ali"))
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerAliMixin {
    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void milf$finishTheLootInfoReadFirst(Collection<String> selectedPacks, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        AliAsyncRead.awaitIdle((MinecraftServer) (Object) this);
    }
}
