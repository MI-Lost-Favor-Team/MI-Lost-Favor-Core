package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.knife.KnifeForm;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFDataComponents {

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MILostFavorCore.NAMESPACE);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> ARTIFACT_STEP = COMPONENTS.registerComponentType("artifact_step",
            builder -> builder.persistent(CompoundTag.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<KnifeForm>> KNIFE_FORM = COMPONENTS.registerComponentType("knife_form",
            builder -> builder.persistent(KnifeForm.CODEC).networkSynchronized(KnifeForm.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        COMPONENTS.addAlias(MILostFavorCore.locate("sealed_choice"), ResourceLocation.fromNamespaceAndPath("apothic_spoils", "sealed_choice"));
        COMPONENTS.register(eventBus);
    }
}
