package dev.wp.milfcore.common.compat.animus;

import com.breakinblocks.animusnv.items.ItemKeyBinding;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.item.IBindable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class KeyOfBinding {
    public static final String SLOT = "bindingkey";

    private KeyOfBinding() {
    }

    public static Binding resolve(Player player, ItemStack stack, Binding original) {
        if (stack.getItem() instanceof ItemKeyBinding) {
            return original;
        }
        Binding offhand = keyBinding(player.getOffhandItem());
        if (offhand != null) {
            return offhand;
        }
        ICurioStacksHandler slot = CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.getStacksHandler(SLOT))
                .orElse(null);
        Binding curio = null;
        if (slot != null) {
            for (int i = 0; i < slot.getSlots() && curio == null; i++) {
                curio = keyBinding(slot.getStacks().getStackInSlot(i));
            }
        }
        return curio != null ? curio : original;
    }

    private static Binding keyBinding(ItemStack stack) {
        if (stack.getItem() instanceof ItemKeyBinding key) {
            return ((IBindable) key).getBinding(stack);
        }
        return null;
    }
}
