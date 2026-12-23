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
        add("milf.artifact.strike", "Бей по сфере в такт её пульсу [%s]");
        add("item.milf.sealed_gear", "Запечатанное снаряжение");
        add("item.milf.sealed_gear.weapon", "Запечатанное оружие");
        add("item.milf.sealed_gear.armor", "Запечатанная броня");
        add("item.milf.sealed_gear.tool", "Запечатанный инструмент");
        add("item.milf.sealed_gear.tooltip", "Внутри три вещи. Забрать можно только одну.");
        add("item.milf.sealed_gear.cost", "Используй, чтобы открыть: %s");
        add("item.milf.sealed_gear.paid", "Оплачено. Используй, чтобы выбрать.");
        add("item.milf.sealed_gear.choose", "Забери одну. Остальные рассыплются.");
        add("item.milf.faded_tome", "Выцветший фолиант");
        add("item.milf.faded_tome.weapon", "Выцветший фолиант оружия");
        add("item.milf.faded_tome.armor", "Выцветший фолиант брони");
        add("item.milf.faded_tome.tool", "Выцветший фолиант инструментов");
        add("item.milf.faded_tome.any", "Выцветший фолиант");
        add("item.milf.faded_tome.tooltip", "Ещё можно разобрать три зачарования. Чернил хватит только на одно.");
        add("item.milf.faded_tome.cost", "Используй на столе зачарований: %s");
        add("item.milf.faded_tome.paid", "Оплачено. Используй на столе зачарований, чтобы выбрать.");
        add("item.milf.faded_tome.choose", "Восстанови одно. Остальные исчезнут.");
        add("item.milf.faded_tome.needs_table", "Буквы слишком бледные. Может, их проявит стол зачарований.");
        add("milf.sealed.levels", "уровней: %s");
        add("milf.sealed.cannot_pay", "Нужно: %s");
        add("item.milf.ritual_knife", "Ритуальный нож");
        add("item.milf.ritual_knife.arthana", "Артана");
        add("item.milf.ritual_knife.arthana.power", "Звери отдают ножу редкие трофеи");
        add("item.milf.ritual_knife.athame", "Атамэ");
        add("item.milf.ritual_knife.athame.power", "Глубже ранит нежить и тварей Края, находит скрытые травы");
        add("item.milf.ritual_knife.hallowed", "Освящённый атамэ");
        add("item.milf.ritual_knife.hallowed.power", "Жжёт нежить и лечит вас с каждым убийством");
        add("item.milf.ritual_knife.defiled", "Осквернённый атамэ");
        add("item.milf.ritual_knife.defiled.power", "Добивает раненых за каплю вашей крови");
        add("item.milf.crimson_veil_elixir", "Эликсир Багряной Завесы");
        add("item.milf.crimson_veil_vial", "Фиал Багряной Завесы");
        add("item.milf.crimson_veil_vial.tooltip", "Он жаждет крови, пролитой клинком, который выбрал хозяина");
        add("item.milf.crimson_veil_vial.usage", "Фиал в левую руку, ритуальный нож в правую, удерживайте ПКМ");
        add("item.milf.crimson_veil_vial.undecided", "Клинок ещё никому не служит. Варево не откликается");
        add("item.milf.crimson_veil_vial.too_weak", "В вас осталось слишком мало крови");
        addBlock(MILFBlocks.PHANTOM_PLUSH, "Плюшевый White_Phant0m");
        addConfigTranslations();
    }

    private void addConfigTranslations() {
        add("milfcore.configuration.title", "Настройки %s");
        add("milfcore.configuration.section.milfcore.client.toml", "Настройки клиента");
        add("milfcore.configuration.section.milfcore.client.toml.title", "Настройки клиента %s");
        add("milfcore.configuration.section.milfcore.common.toml", "Общие настройки");
        add("milfcore.configuration.section.milfcore.common.toml.title", "Общие настройки %s");

        addConfig("temporalPouchHud", "HUD ускорителя времени", "Показывать запас времени в самом заполненном ускорителе времени.");
        addConfig("arsLecternDisableSearchAutofocus", "Кафедра без автопоиска", "Открывать кафедру-хранилище Ars Nouveau, не ставя курсор в строку поиска.");
        addConfig("arsLecternCloseOnInventoryKey", "Закрывать кафедру инвентарём", "Закрывать кафедру-хранилище Ars Nouveau клавишей инвентаря, если курсор не в строке поиска.");
        addConfig("apothicSearchDisableAutofocus", "Apotheosis без автопоиска", "Открывать шкатулку для самоцветов Apotheosis и библиотеку чар Apothic Enchanting, не ставя курсор в строку поиска. Пока курсор не в ней, их можно закрыть клавишей инвентаря.");
        addConfig("malumCodexFillScreen", "Кодекс Malum на весь экран", "Растягивать карту изучения в Энциклопедии Арканы из Malum (а также карты Gaze и Dreadful Curses) на всё окно.");

        addConfig("clavis_apotheosis", "Замки Apotheosis", "Множители сложности замков Clavis для добычи из Apotheosis. На эти числа умножается ценность предмета.");
        addConfig("rarity", "Редкость снаряжения", "Снаряжение с аффиксами, по редкости Apotheosis.");
        addConfig("uncommon", "Необычное", "Множитель сложности замка для необычного снаряжения с аффиксами.");
        addConfig("rare", "Редкое", "Множитель сложности замка для редкого снаряжения с аффиксами.");
        addConfig("epic", "Эпическое", "Множитель сложности замка для эпического снаряжения с аффиксами.");
        addConfig("mythic", "Мифическое", "Множитель сложности замка для мифического снаряжения с аффиксами.");
        addConfig("purity", "Чистота самоцветов", "Самоцветы, по чистоте.");
        addConfig("chipped", "Надколотый", "Множитель сложности замка для надколотых самоцветов.");
        addConfig("flawed", "Низкосортный", "Множитель сложности замка для низкосортных самоцветов.");
        addConfig("normal", "Обычный", "Множитель сложности замка для обычных самоцветов.");
        addConfig("flawless", "Безупречный", "Множитель сложности замка для безупречных самоцветов.");
        addConfig("perfect", "Совершенный", "Множитель сложности замка для совершенных самоцветов.");

        addConfig("faded_tomes", "Выцветшие фолианты", "Выцветшие фолианты, которые заменяют зачарованные книги в луте.");
        addConfig("enchantment_blacklist", "Чёрный список зачарований", "Зачарования, которые фолиант никогда не предложит. ID (minecraft:mending) или теги (#minecraft:treasure).");
    }

    private void addConfig(String key, String name, String tooltip) {
        add("milfcore.configuration." + key, name);
        add("milfcore.configuration." + key + ".tooltip", tooltip);
    }
}
