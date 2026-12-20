package dev.wp.milfcore.common.compat.animus;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.arsnouveau.BlockEntityArcaneRune;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import net.minecraft.world.level.Level;

public final class ArcaneRuneSource {
    public static final int RANGE = 10;

    public static int topUp(BlockEntityArcaneRune rune, int stored) {
        Level level = rune.getLevel();
        int drain = AnimusConfig.arsNouveau.arcaneRuneDrainAmount.get();

        if (level == null || stored >= drain) return stored;

        int missing = drain - stored;

        if (SourceUtil.takeSourceMultipleWithParticles(rune.getBlockPos(), level, RANGE, missing) == null) return stored;

        rune.addSource(missing);

        return rune.getSource();
    }

    private ArcaneRuneSource() {
    }
}
