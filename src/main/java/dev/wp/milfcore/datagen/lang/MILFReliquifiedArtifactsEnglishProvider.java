package dev.wp.milfcore.datagen.lang;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MILFReliquifiedArtifactsEnglishProvider extends LanguageProvider {
    public MILFReliquifiedArtifactsEnglishProvider(PackOutput output) {
        super(output, "reliquified_artifacts", "en_us");
    }

    @Override
    protected void addTranslations() {
        add("relics.description.crystal_heart.ability.heart.rank_modifier.survival", "If an incoming hit exceeds %5$s%% of the relic holder's maximum health, they gain Immortality for %6$s seconds. This effect has a cooldown of %7$s seconds.");
    }
}
