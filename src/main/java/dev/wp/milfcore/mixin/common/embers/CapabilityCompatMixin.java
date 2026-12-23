package dev.wp.milfcore.mixin.common.embers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.wp.milfcore.common.compat.embers.ReflectionMemo;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.lang.reflect.Method;

@Restriction(require = @Condition("embers"))
@Mixin(targets = "com.rekindled.embers.util.CapabilityCompat", remap = false)
public abstract class CapabilityCompatMixin {
    @WrapOperation(
            method = "getCapability(Ljava/lang/Object;Lcom/rekindled/embers/compat/legacy/capabilities/Capability;Lnet/minecraft/core/Direction;)Lcom/rekindled/embers/compat/legacy/LazyOptional;",
            remap = false,
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;", remap = false)
    )
    private static Method milf$memoizedGetMethod(Class<?> type, String name, Class<?>[] parameters, Operation<Method> original) throws NoSuchMethodException {
        return ReflectionMemo.getMethod(type, name, parameters);
    }
}
