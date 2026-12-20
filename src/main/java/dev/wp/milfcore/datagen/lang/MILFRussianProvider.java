package dev.wp.milfcore.datagen.lang;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MILFRussianProvider extends LanguageProvider {
    public MILFRussianProvider(PackOutput output) {
        super(output, MILostFavorCore.NAMESPACE, "ru_ru");
    }

    @Override
    protected void addTranslations() {
        add("tooltip.ars_nouveau.sorting_2", "Творческая вкладка");
        add("message.milf.team_advancement.members", "Участники команды:");
        add("key.categories.milf", "MI:Lost Favor");
        add("key.milf.use_pouch", "Использовать ускоритель времени из слота");
        add("key.milf.toggle_pouch_hud", "Вкл/выкл HUD ускорителя времени");
        add("curios.identifier.time_sand_pouch", "Ускоритель времени");
        add("tooltip.milf.ode_to_living_animals", "§5- Ваши атаки не наносят урона §6защищённым§5 животным.");
        add("tooltip.milf.ode_to_living_revoke", "§5Атакуйте этим предметом, чтобы снять защиту");
        add("tooltip.milf.ode_to_living_kind", "§5с этого вида животных.");
        add("tooltip.milf.ode_to_living_use", "§dИспользуйте, чтобы усмирить животных и дать им защитные эффекты.");
        add("tooltip.milf.ode_to_living_reset", "§8Используйте крадучись, чтобы очистить список защищённых.");
        add("message.milf.ode_to_living.reset_done", "Чёрный список сброшен.");
        add("message.milf.ode_to_living.reset_warning", "ВНИМАНИЕ: нажмите ПКМ крадучись ещё %1$s раз(а), чтобы сбросить чёрный список (%2$s/%3$s)");
        add("milf.artifact.wants", "Сфера жаждет:");
        addBlock(MILFBlocks.PHANTOM_PLUSH, "Плюшевый White_Phant0m");
    }
}
