package dev.wp.milfcore.mixin.common.apothic_enchanting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryTile;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Restriction(require = @Condition("apothic_enchanting"))
@Mixin(value = EnchLibraryTile.class, remap = false)
public abstract class EnchLibraryTileMixin {
    @Shadow
    @Final
    protected Object2IntMap<Holder<Enchantment>> maxLevels;

    @Shadow
    @Final
    protected int maxLevel;

    @ModifyReturnValue(method = "getEnchantmentCap", at = @At("RETURN"))
    private int milf$libraryCapIgnoresEnchantmentMax(int original) {
        return this.maxLevel;
    }

    @ModifyExpressionValue(
            method = "canExtract",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/shadowsoffire/apothic_enchanting/library/EnchLibraryTile;getMax(Lnet/minecraft/core/Holder;)I"
            )
    )
    private int milf$extractAgainstStoredLevel(int original, @Local(argsOnly = true) Holder<Enchantment> ench) {
        return this.maxLevels.getInt(ench);
    }
}
