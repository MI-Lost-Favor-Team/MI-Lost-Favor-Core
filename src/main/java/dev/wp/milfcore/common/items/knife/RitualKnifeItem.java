package dev.wp.milfcore.common.items.knife;

import dev.wp.milfcore.registries.MILFDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public class RitualKnifeItem extends SwordItem {

    private static final ResourceLocation EIDOLON_ATHAME = ResourceLocation.fromNamespaceAndPath("eidolon_repraised", "athame");
    private static final float EXECUTION_COST = 1F;

    public RitualKnifeItem(Properties properties) {
        super(Tiers.GOLD, properties);
    }

    public static KnifeForm form(ItemStack stack) {
        return stack.getOrDefault(MILFDataComponents.KNIFE_FORM, KnifeForm.ARTHANA);
    }

    public static void reshape(ItemStack stack, KnifeForm form) {
        stack.set(MILFDataComponents.KNIFE_FORM, form);
        applyFormAttributes(stack, form);
    }

    private static void applyFormAttributes(ItemStack stack, KnifeForm form) {
        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : form.attributes().modifiers()) {
            modifiers = modifiers.withModifierAdded(entry.attribute(), entry.modifier(), entry.slot());
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
    }

    @Override
    public void verifyComponentsAfterLoad(ItemStack stack) {
        KnifeForm form = form(stack);
        if (form != KnifeForm.ARTHANA) {
            applyFormAttributes(stack, form);
        }
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || !form(weapon).includes(KnifeForm.ATHAME)) {
            return 0F;
        }
        if (target.getType().is(EntityTypeTags.UNDEAD)) {
            return form(weapon).includes(KnifeForm.HALLOWED) ? 8F : 4F;
        }
        return target instanceof EnderMan || target instanceof Endermite ? damage * 3F : 0F;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            KnifeForm form = form(stack);
            if (form.includes(KnifeForm.HALLOWED) && target.isDeadOrDying()) {
                player.heal(2F);
            }
            if (form.includes(KnifeForm.DEFILED) && !(target instanceof Player)) {
                execute(target, player);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    private static void execute(LivingEntity target, Player player) {
        float threshold = Math.min(target.getMaxHealth() * 0.2F, 20F);
        if (target.isDeadOrDying() || target.getHealth() > threshold || player.getHealth() <= EXECUTION_COST) {
            return;
        }
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().playerAttack(player), 1000F);
        if (target.isDeadOrDying()) {
            player.hurt(player.damageSources().magic(), EXECUTION_COST);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return form(context.getItemInHand()).includes(KnifeForm.ATHAME)
                ? BuiltInRegistries.ITEM.get(EIDOLON_ATHAME).useOn(context)
                : super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && BloodOffering.holdsVial(player)) {
            return BloodOffering.start(player, player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return BloodOffering.DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (!BloodOffering.holdsVial(entity)) {
            entity.stopUsingItem();
        } else if (remainingTicks % 8 == 0 && !level.isClientSide()) {
            level.playSound(null, entity.blockPosition(), SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON, SoundSource.PLAYERS, 1F, 0.8F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            BloodOffering.finish(player, stack);
        }
        return stack;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copyWithCount(1);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return getDescriptionId() + "." + form(stack).getSerializedName();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        KnifeForm current = form(stack);
        for (KnifeForm form : KnifeForm.values()) {
            if (current.includes(form)) {
                tooltip.add(Component.translatable(getDescriptionId() + "." + form.getSerializedName() + ".power").withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
