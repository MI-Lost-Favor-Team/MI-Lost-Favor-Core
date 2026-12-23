package dev.wp.milfcore.mixin.client.embersquesting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.client.feature.creative.CreativeTabBuildMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Restriction(require = @Condition("embersquesting"))
@Mixin(targets = "dev.tysontheember.embersquesting.client.inventory.QuestItems", remap = false)
public abstract class QuestItemsMixin {
    @Shadow
    @Final
    private static Map<?, ?> cache;

    @Unique
    private static List<?> milf$visible;

    @Unique
    private static final Map<Object, Component> milf$titles = new IdentityHashMap<>();

    @Unique
    private static int milf$generation = -1;

    @Inject(method = "quests", at = @At("HEAD"), remap = false)
    private static void milf$startGeneration(ItemStack stack, CallbackInfoReturnable<List<?>> cir) {
        int generation = CreativeTabBuildMemo.generation();
        if (!cache.isEmpty() && generation == milf$generation) return;
        milf$generation = generation;
        milf$visible = null;
        milf$titles.clear();
    }

    @WrapOperation(
            method = "quests",
            remap = false,
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;", remap = false)
    )
    private static List<?> milf$memoizedVisibleQuests(Stream<?> stream, Operation<List<?>> original) {
        List<?> visible = milf$visible;
        if (visible == null) {
            visible = original.call(stream);
            milf$visible = visible;
        }
        return visible;
    }

    @WrapOperation(
            method = "tooltip",
            remap = false,
            at = @At(value = "INVOKE", target = "Ldev/tysontheember/embersquesting/client/ui/Description;title(Ldev/tysontheember/embersquesting/quest/Quest;)Lnet/minecraft/network/chat/Component;", remap = false)
    )
    private static Component milf$memoizedTitle(@Coerce Object quest, Operation<Component> original) {
        Component title = milf$titles.get(quest);
        if (title == null) {
            title = original.call(quest);
            milf$titles.put(quest, title);
        }
        return title;
    }
}
