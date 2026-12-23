package dev.wp.milfcore.mixin.common.enigmaticlegacyplus;

import auviotre.enigmatic.legacy.contents.item.books.LivingOde;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Unique;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import java.util.List;

@Restriction(require = @Condition("enigmaticlegacyplus"))
@Mixin(value = LivingOde.class, remap = false)
public abstract class LivingOdeMixin {
    @ModifyExpressionValue(
            method = "interactLivingEntity",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lauviotre/enigmatic/legacy/contents/item/books/LivingOde;containInList(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z"
            )
    )
    private static boolean milf$protectOnUseOnly(boolean listed) {
        return !listed;
    }

    @WrapOperation(
            method = "interactLivingEntity",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lauviotre/enigmatic/legacy/contents/item/books/LivingOde;removeFromList(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V"
            )
    )
    private static void milf$addToListOnUse(ItemStack stack, LivingEntity target, Operation<Void> original) {
        LivingOde.addBlackList(stack, target);
    }

    @Unique private static final int MILF$CLICKS_REQUIRED = 3;
    @Unique private static final long MILF$WINDOW_TICKS = 60L;
    @Unique private static final Map<UUID, long[]> MILF$PROGRESS = new HashMap<>(); // [count, lastTick]

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        List<String> protectedTypes = stack.get(EnigmaticComponents.BLACKLIST.get());

        if (!player.isShiftKeyDown() || protectedTypes == null || protectedTypes.isEmpty()) {
            if (!level.isClientSide()) MILF$PROGRESS.remove(player.getUUID());
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        long now = level.getGameTime();
        MILF$PROGRESS.values().removeIf(entry -> now - entry[1] > MILF$WINDOW_TICKS);
        long[] p = MILF$PROGRESS.computeIfAbsent(player.getUUID(), k -> new long[]{0L, now});
        if (now - p[1] > MILF$WINDOW_TICKS) p[0] = 0L;
        p[0]++;
        p[1] = now;

        if (p[0] >= MILF$CLICKS_REQUIRED) {
            MILF$PROGRESS.remove(player.getUUID());
            stack.remove(EnigmaticComponents.BLACKLIST.get());
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.2F);
            player.displayClientMessage(
                    Component.translatable("message.milf.ode_to_living.reset_done").withStyle(ChatFormatting.GREEN), true);
        } else {
            player.displayClientMessage(
                    Component.translatable("message.milf.ode_to_living.reset_warning",
                                    MILF$CLICKS_REQUIRED - p[0], p[0], MILF$CLICKS_REQUIRED)
                            .withStyle(ChatFormatting.RED), true);
        }
        return InteractionResultHolder.success(stack);
    }
}
