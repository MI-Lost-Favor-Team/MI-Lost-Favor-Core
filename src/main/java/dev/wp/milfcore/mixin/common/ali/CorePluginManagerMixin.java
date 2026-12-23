package dev.wp.milfcore.mixin.common.ali;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.compat.ali.AliAsyncRead;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;

@Restriction(require = {@Condition("ali"), @Condition("aci")})
@Mixin(targets = "com.yanny.aci.manager.CorePluginManager", remap = false)
public abstract class CorePluginManagerMixin {
    @WrapMethod(method = "reloadServer()V", remap = false)
    private void milf$finishTheReadFirst(Operation<Void> original) {
        milf$await();
        original.call();
    }

    @WrapMethod(method = "deregisterServerEvent()V", remap = false)
    private void milf$finishTheReadBeforeShutdown(Operation<Void> original) {
        milf$await();
        original.call();
    }

    private static void milf$await() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) AliAsyncRead.awaitIdle(server);
    }
}
