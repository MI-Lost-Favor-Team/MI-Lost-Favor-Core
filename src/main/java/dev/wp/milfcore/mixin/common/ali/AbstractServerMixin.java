package dev.wp.milfcore.mixin.common.ali;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.wp.milfcore.common.compat.ali.AliAsyncRead;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Restriction(require = @Condition("ali"))
@Mixin(targets = "com.yanny.ali.network.AbstractServer", remap = false)
public abstract class AbstractServerMixin {
    @Shadow
    public abstract void syncLootTables(Player player);

    @WrapMethod(method = "readLootTables(Lnet/minecraft/server/ReloadableServerRegistries$Holder;)V", remap = false)
    private void milf$readOffTheServerThread(ReloadableServerRegistries.Holder manager, Operation<Void> original) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) original.call(manager);
        else AliAsyncRead.submit(server, () -> original.call(manager));
    }

    @WrapMethod(method = "syncLootTables(Lnet/minecraft/world/entity/player/Player;)V", remap = false)
    private void milf$syncWhenTheReadIsDone(Player player, Operation<Void> original) {
        if (AliAsyncRead.busy() && player instanceof ServerPlayer serverPlayer) AliAsyncRead.defer(serverPlayer, () -> this.syncLootTables(serverPlayer));
        else original.call(player);
    }
}
