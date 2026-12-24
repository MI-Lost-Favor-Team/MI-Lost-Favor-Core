package dev.wp.milfcore.mixin.common.animusnv;

import com.breakinblocks.animusnv.items.sigils.effects.ChainsSigilEffect;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Restriction(require = @Condition("animusnv"))
@Mixin(value = ChainsSigilEffect.class, remap = false)
public abstract class ChainsSigilEffectMixin {
    @ModifyArg(
            method = "getTargetEntity",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
            ),
            index = 2
    )
    private Vec3 milf$stopAtWalls(Entity player, Vec3 eye, Vec3 reach, AABB searchBox, Predicate<Entity> filter, double distance) {
        return player.level().clip(new ClipContext(eye, reach, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
    }
}
