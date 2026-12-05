package dev.wp.milfcore.mixin.client.ars_nouveau;

import com.hollingsworth.arsnouveau.client.emi.EmiLecternRecipeHandler;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiRecipeFiller;
import dev.wp.milfcore.networking.payloads.LecternCraftPayload;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Restriction(
        require = {
                @Condition("ars_nouveau"),
                @Condition("emi")
        }
)
@Mixin(EmiLecternRecipeHandler.class)
public abstract class EmiLecternRecipeHandlerMixin {
    @Inject(method = "craft", at = @At("HEAD"), cancellable = true)
    private void milf$craftWithNativeSelection(EmiRecipe recipe, EmiCraftContext<?> context, CallbackInfoReturnable<Boolean> cir) {
        int destination = switch (context.getDestination()) {
            case CURSOR -> LecternCraftPayload.CURSOR;
            case INVENTORY -> LecternCraftPayload.INVENTORY;
            case NONE -> LecternCraftPayload.FILL;
        };
        if (destination != LecternCraftPayload.FILL && !context.getScreenHandler().getCarried().isEmpty()) {
            cir.setReturnValue(false);
            return;
        }
        @SuppressWarnings({"rawtypes", "unchecked"})
        List<ItemStack> selected = EmiRecipeFiller.getStacks((StandardRecipeHandler) (Object) this, recipe, context.getScreen(), 64);
        if (selected == null) {
            cir.setReturnValue(false);
            return;
        }
        List<List<ItemStack>> inputs = milf$candidates(recipe.getInputs(), selected);
        PacketDistributor.sendToServer(new LecternCraftPayload(
                context.getScreenHandler().containerId,
                destination,
                context.getAmount(),
                inputs));
        cir.setReturnValue(true);
    }

    private static List<List<ItemStack>> milf$candidates(List<EmiIngredient> ingredients, List<ItemStack> selected) {
        List<List<ItemStack>> inputs = new ArrayList<>(selected.size());
        for (int i = 0; i < selected.size(); i++) {
            ItemStack chosen = selected.get(i);
            if (chosen.isEmpty() || i >= ingredients.size()) {
                inputs.add(List.of());
                continue;
            }
            ItemStack head = chosen;
            for (int j = 0; j < i; j++) {
                if (!selected.get(j).isEmpty() && EmiIngredient.areEqual(ingredients.get(i), ingredients.get(j))) {
                    head = selected.get(j);
                    break;
                }
            }
            List<ItemStack> candidates = new ArrayList<>();
            candidates.add(head.copyWithCount(1));
            if (!ItemStack.isSameItemSameComponents(chosen, head)) {
                candidates.add(chosen.copyWithCount(1));
            }
            for (EmiStack stack : ingredients.get(i).getEmiStacks()) {
                if (candidates.size() >= LecternCraftPayload.MAX_CANDIDATES) {
                    break;
                }
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty()) {
                    candidates.add(item.copyWithCount(1));
                }
            }
            inputs.add(candidates);
        }
        return inputs;
    }
}
