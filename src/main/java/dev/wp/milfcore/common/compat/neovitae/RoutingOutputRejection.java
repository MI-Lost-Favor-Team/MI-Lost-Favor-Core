package dev.wp.milfcore.common.compat.neovitae;

import com.breakinblocks.neovitae.api.routing.IFilterKey;
import com.breakinblocks.neovitae.api.routing.IItemFilter;
import com.breakinblocks.neovitae.common.routing.BasicItemFilter;
import com.breakinblocks.neovitae.common.routing.BlacklistItemFilter;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class RoutingOutputRejection {
    private RoutingOutputRejection() {
    }

    public static boolean rejects(IItemFilter output, ItemStack stack) {
        Class<?> type = output.getClass();
        if (type == BasicItemFilter.class) {
            List<IFilterKey> keys = output.getFilterList();
            for (int i = 0, size = keys.size(); i < size; i++) {
                IFilterKey key = keys.get(i);
                if (key.doesStackMatch(stack)) {
                    return key.getCount() <= 0;
                }
            }
            return true;
        }
        if (type == BlacklistItemFilter.class) {
            List<IFilterKey> keys = output.getFilterList();
            for (int i = 0, size = keys.size(); i < size; i++) {
                if (keys.get(i).doesStackMatch(stack)) {
                    return true;
                }
            }
        }
        return false;
    }
}
