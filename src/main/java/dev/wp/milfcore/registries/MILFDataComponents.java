package dev.wp.milfcore.registries;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.common.items.artifact.ArtifactStep;
import dev.wp.milfcore.common.items.knife.KnifeForm;
import dev.wp.milfcore.common.items.sealed.SealedChoice;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MILFDataComponents {

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MILostFavorCore.NAMESPACE);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ArtifactStep>> ARTIFACT_STEP = COMPONENTS.registerComponentType("artifact_step",
            builder -> builder.persistent(ArtifactStep.CODEC).networkSynchronized(ArtifactStep.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SealedChoice>> SEALED_CHOICE = COMPONENTS.registerComponentType("sealed_choice",
            builder -> builder.persistent(SealedChoice.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<KnifeForm>> KNIFE_FORM = COMPONENTS.registerComponentType("knife_form",
            builder -> builder.persistent(KnifeForm.CODEC).networkSynchronized(KnifeForm.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
