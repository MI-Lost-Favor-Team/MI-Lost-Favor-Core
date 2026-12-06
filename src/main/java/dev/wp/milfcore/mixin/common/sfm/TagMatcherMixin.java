package dev.wp.milfcore.mixin.common.sfm;

import ca.teamdman.sfml.ast.TagMatcher;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Restriction(require = @Condition("sfm"))
@Mixin(value = TagMatcher.class, remap = false)
public abstract class TagMatcherMixin {
    @Unique
    private final Map<ResourceLocation, Boolean> milf$results = new ConcurrentHashMap<>();

    @WrapMethod(method = "testResourceLocation", remap = false)
    private boolean milf$memoizeTest(ResourceLocation location, Operation<Boolean> original) {
        Boolean cached = milf$results.get(location);
        if (cached != null) {
            return cached;
        }
        boolean result = original.call(location);
        milf$results.put(location, result);
        return result;
    }
}
