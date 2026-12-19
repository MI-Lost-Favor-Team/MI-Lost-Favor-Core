package dev.wp.milfcore.mixin.common.eccentrictome;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.wp.milfcore.common.compat.eccentrictome.TomeBooks;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import website.eccentric.tome.AttachmentRecipe;

@Restriction(require = @Condition("eccentrictome"))
@Mixin(value = AttachmentRecipe.class, remap = false)
public abstract class AttachmentRecipeMixin {
    @ModifyReturnValue(method = "isTarget", at = @At("RETURN"))
    private boolean milf$tomeBooks(boolean original, ItemStack stack) {
        return original || TomeBooks.isBook(stack);
    }
}
