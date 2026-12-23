package dev.wp.milfcore.mixin.common.astages;

import com.alessandro.astages.api.loot.ALootPayload;
import com.alessandro.astages.engine.server.restriction.ALootRestriction;
import com.alessandro.astages.engine.store.Attributes;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Restriction(require = @Condition("astages"))
@Mixin(value = ALootRestriction.class, remap = false)
public abstract class ALootRestrictionMixin {
    @Shadow
    @Final
    private Set<Block> restrictedBlocks;

    @Shadow
    @Final
    private Set<BlockState> restrictedBlockStates;

    @Shadow
    @Final
    private Set<BlockState> ignoredBlockStates;

    @Shadow
    @Final
    private Set<EntityType<?>> entities;

    @Shadow
    @Final
    private Set<DamageType> damageTypes;

    @Shadow
    @Final
    private Set<ResourceLocation> lootTables;

    @Shadow
    @Final
    private Set<Item> restrictedItems;

    @Shadow
    @Final
    private Set<TagKey<Item>> restrictedTags;

    @Shadow
    @Final
    private Set<String> restrictedMods;

    @Shadow
    @Final
    private Set<Item> ignoredItems;

    @Shadow
    @Final
    private Set<TagKey<Item>> ignoredTags;

    @Shadow
    private boolean checkBlock(ItemStack stack, ALootPayload payload) {
        throw new AssertionError();
    }

    @Shadow
    private boolean checkEntity(ItemStack stack, ALootPayload payload) {
        throw new AssertionError();
    }

    @Shadow
    private boolean checkDamageType(ItemStack stack, ALootPayload payload) {
        throw new AssertionError();
    }

    @Shadow
    private boolean checkLootTable(ItemStack stack, ALootPayload payload) {
        throw new AssertionError();
    }

    @Inject(method = "isRestricted(Lnet/minecraft/world/item/ItemStack;Lcom/alessandro/astages/api/loot/ALootPayload;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$evaluateWithoutCheckSet(ItemStack stack, ALootPayload payload, CallbackInfoReturnable<Boolean> cir) {
        ALootRestriction self = (ALootRestriction) (Object) this;
        if (self.<Boolean>get(Attributes.APPLY_EVERYWHERE)) return;
        boolean restricted = (!this.restrictedBlocks.isEmpty() || !this.restrictedBlockStates.isEmpty() || !this.ignoredBlockStates.isEmpty())
                && this.checkBlock(stack, payload)
                || !this.entities.isEmpty() && this.checkEntity(stack, payload)
                || !this.damageTypes.isEmpty() && this.checkDamageType(stack, payload)
                || !this.lootTables.isEmpty() && this.checkLootTable(stack, payload);
        cir.setReturnValue(restricted);
    }

    @Inject(method = "isRestricted(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void milf$matchWithoutStreams(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.isEmpty()) {
            cir.setReturnValue(false);
            return;
        }
        Item item = stack.getItem();
        if (!this.ignoredItems.isEmpty() && this.ignoredItems.contains(item)) {
            cir.setReturnValue(false);
            return;
        }
        if (!this.ignoredTags.isEmpty() && milf$anyTag(this.ignoredTags, stack)) {
            cir.setReturnValue(false);
            return;
        }
        ResourceLocation registry = BuiltInRegistries.ITEM.getKey(item);
        if (registry != null && !this.restrictedMods.isEmpty() && this.restrictedMods.contains(registry.getNamespace())) {
            cir.setReturnValue(true);
            return;
        }
        cir.setReturnValue(!this.restrictedTags.isEmpty() && milf$anyTag(this.restrictedTags, stack) || !this.restrictedItems.isEmpty() && this.restrictedItems.contains(item));
    }

    private static boolean milf$anyTag(Set<TagKey<Item>> tags, ItemStack stack) {
        for (TagKey<Item> tag : tags) if (stack.is(tag)) return true;
        return false;
    }
}
