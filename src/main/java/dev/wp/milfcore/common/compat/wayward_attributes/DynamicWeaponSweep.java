package dev.wp.milfcore.common.compat.wayward_attributes;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import team.lodestar.wayward_attributes.registry.WaywardAttributeTypes;
import team.lodestar.wayward_attributes.tweaks.SweepAttackTweaks;

public final class DynamicWeaponSweep {

    private static final double SWEEP_DAMAGE_RATIO = 0.25;
    private static final double SWEEP_RADIUS = 0.75;

    private DynamicWeaponSweep() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, DynamicWeaponSweep::onAttributesQueried);
    }

    public static boolean hasNoStoredAttributes(DataComponentMap components) {
        return components.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().isEmpty();
    }

    private static void onAttributesQueried(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!event.getModifiers().isEmpty()
                && hasNoStoredAttributes(stack.getComponents())
                && stack.canPerformAction(ItemAbilities.SWORD_SWEEP)) {
            event.addModifier(Attributes.SWEEPING_DAMAGE_RATIO,
                    new AttributeModifier(SweepAttackTweaks.BASE_SWEEP_DAMAGE, SWEEP_DAMAGE_RATIO, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            event.addModifier(WaywardAttributeTypes.SWEEPING_DAMAGE_RADIUS,
                    new AttributeModifier(SweepAttackTweaks.BASE_SWEEP_RADIUS, SWEEP_RADIUS, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
    }
}
