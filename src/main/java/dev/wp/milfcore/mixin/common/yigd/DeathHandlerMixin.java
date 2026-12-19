package dev.wp.milfcore.mixin.common.yigd;

import auviotre.enigmatic.legacy.handlers.SoulArchive;
import com.b1n_ry.yigd.DeathHandler;
import com.b1n_ry.yigd.components.ExpComponent;
import com.b1n_ry.yigd.components.GraveComponent;
import com.b1n_ry.yigd.components.InventoryComponent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.compat.enigmaticgraves.EnigmaticGraves;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Restriction(require = {@Condition("yigd"), @Condition("enigmaticlegacyplus")})
@Mixin(value = DeathHandler.class, remap = false)
public abstract class DeathHandlerMixin {
    @WrapOperation(
            method = "<init>",
            remap = false,
            at = @At(value = "NEW", target = "com/b1n_ry/yigd/components/GraveComponent")
    )
    private GraveComponent milf$graveAtRespawn(
            ResolvableProfile owner,
            InventoryComponent inventory,
            ExpComponent exp,
            ServerLevel world,
            Vec3 pos,
            Component deathMessage,
            UUID killerId,
            Operation<GraveComponent> original,
            @Local(argsOnly = true) ServerPlayer player
    ) {
        if (EnigmaticGraves.escapesToRespawn(player)) {
            SoulArchive.DimensionalPosition respawn = EnigmaticGraves.respawnPosition(player);
            return original.call(owner, inventory, exp, respawn.getWorld(), EnigmaticGraves.graveOrigin(respawn), deathMessage, killerId);
        }
        return original.call(owner, inventory, exp, world, pos, deathMessage, killerId);
    }
}
