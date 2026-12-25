package dev.wp.milfcore.datagen.lang;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MILFReliquifiedArtifactsRussianProvider extends LanguageProvider {
    public MILFReliquifiedArtifactsRussianProvider(PackOutput output) {
        super(output, "reliquified_artifacts", "ru_ru");
    }

    @Override
    protected void addTranslations() {
        add("relics.description.crystal_heart.ability.heart.rank_modifier.survival", "Если входящий удар превышает %5$s%% от максимального здоровья носителя реликвии, он получает эффект бессмертия на %6$s секунд. Перезарядка эффекта — %7$s секунд.");
    }
}
