package dev.wp.milfcore.common.compat.sophisticatedstorage;

import net.neoforged.neoforge.fluids.FluidStack;

public interface RememberedFluid {
    String TAG = "lockedFluid";

    FluidStack milf$remembered();

    void milf$remember(FluidStack fluid);

    void milf$rememberUnlocked();
}
