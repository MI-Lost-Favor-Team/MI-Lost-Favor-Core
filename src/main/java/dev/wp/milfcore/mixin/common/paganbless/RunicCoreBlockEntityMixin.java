package dev.wp.milfcore.mixin.common.paganbless;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.pigdad.paganbless.api.blocks.ContainerBlockEntity;
import com.pigdad.paganbless.content.blockentities.RunicCoreBlockEntity;
import com.pigdad.paganbless.content.recipes.RunicRitualRecipe;
import dev.wp.milfcore.common.items.knife.KnifeRebirth;
import dev.wp.milfcore.common.items.knife.RitualKnifeItem;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Restriction(require = @Condition("paganbless"))
@Mixin(value = RunicCoreBlockEntity.class, remap = false)
public abstract class RunicCoreBlockEntityMixin extends ContainerBlockEntity {
    @Shadow
    private Set<BlockPos> runeSlabs;

    private RunicCoreBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "craftItem", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lcom/pigdad/paganbless/content/blockentities/RunicCoreBlockEntity;entityType:Lnet/minecraft/world/entity/EntityType;", shift = At.Shift.AFTER))
    private void milf$offerKnife(Entity sacrifice, CallbackInfo ci) {
        if (!(sacrifice instanceof LivingEntity victim) || !(victim.getKillCredit() instanceof ServerPlayer player)) {
            return;
        }
        Item slab = level.getBlockState(runeSlabs.iterator().next()).getBlock().asItem();
        RunicCoreBlockEntity.getAllRitualRecipes(level.getRecipeManager()).stream()
                .map(RecipeHolder::value)
                .filter(recipe -> recipe.matchesRunes(slab, level))
                .findFirst()
                .map(RunicRitualRecipe::result)
                .filter(result -> KnifeRebirth.offer(player, getItemHandler(), result))
                .ifPresent(result -> level.playSound(null, worldPosition, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.BLOCKS, 1F, 0.6F));
    }

    @ModifyExpressionValue(method = "performRecipe", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack milf$completeRebirth(ItemStack result) {
        ItemStack reborn = KnifeRebirth.complete(getItemHandler(), result);
        if (reborn.getItem() instanceof RitualKnifeItem) {
            level.playSound(null, worldPosition, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1F, 0.7F);
        }
        return reborn;
    }
}
