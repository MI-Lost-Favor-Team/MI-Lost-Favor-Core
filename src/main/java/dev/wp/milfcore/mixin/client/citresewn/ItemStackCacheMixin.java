package dev.wp.milfcore.mixin.client.citresewn;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import schm.shsupercm.citresewn.cit.CITCache;
import schm.shsupercm.citresewn.defaults.cit.types.TypeArmor;
import schm.shsupercm.citresewn.defaults.cit.types.TypeElytra;
import schm.shsupercm.citresewn.defaults.cit.types.TypeEnchantment;
import schm.shsupercm.citresewn.defaults.cit.types.TypeItem;

@Restriction(require = @Condition("citresewn"))
@Mixin(ItemStack.class)
public abstract class ItemStackCacheMixin implements TypeItem.CITCacheItem, TypeArmor.CITCacheArmor, TypeElytra.CITCacheElytra, TypeEnchantment.CITCacheEnchantment {
    @Unique
    private CITCache.Single<TypeItem> milf$cacheTypeItem;

    @Unique
    private CITCache.Single<TypeArmor> milf$cacheTypeArmor;

    @Unique
    private CITCache.Single<TypeElytra> milf$cacheTypeElytra;

    @Unique
    private CITCache.MultiList<TypeEnchantment> milf$cacheTypeEnchantment;

    @Override
    public CITCache.Single<TypeItem> citresewn$getCacheTypeItem() {
        CITCache.Single<TypeItem> cache = milf$cacheTypeItem;
        if (cache == null) {
            milf$cacheTypeItem = cache = new CITCache.Single<>(TypeItem.CONTAINER::getRealTimeCIT);
        }
        return cache;
    }

    @Override
    public CITCache.Single<TypeArmor> citresewn$getCacheTypeArmor() {
        CITCache.Single<TypeArmor> cache = milf$cacheTypeArmor;
        if (cache == null) {
            milf$cacheTypeArmor = cache = new CITCache.Single<>(TypeArmor.CONTAINER::getRealTimeCIT);
        }
        return cache;
    }

    @Override
    public CITCache.Single<TypeElytra> citresewn$getCacheTypeElytra() {
        CITCache.Single<TypeElytra> cache = milf$cacheTypeElytra;
        if (cache == null) {
            milf$cacheTypeElytra = cache = new CITCache.Single<>(TypeElytra.CONTAINER::getRealTimeCIT);
        }
        return cache;
    }

    @Override
    public CITCache.MultiList<TypeEnchantment> citresewn$getCacheTypeEnchantment() {
        CITCache.MultiList<TypeEnchantment> cache = milf$cacheTypeEnchantment;
        if (cache == null) {
            milf$cacheTypeEnchantment = cache = new CITCache.MultiList<>(TypeEnchantment.CONTAINER::getRealTimeCIT);
        }
        return cache;
    }

    @Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
    private void milf$disableDefaultGlint(CallbackInfoReturnable<Boolean> cir) {
        if (TypeEnchantment.CONTAINER.shouldNotApplyDefaultGlint()) {
            cir.setReturnValue(false);
        }
    }
}
