package dev.wp.milfcore.datagen.lang;

import dev.wp.milfcore.MILostFavorCore;
import dev.wp.milfcore.registries.MILFBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MILFEnglishProvider extends LanguageProvider {
    public MILFEnglishProvider(PackOutput output) {
        super(output, MILostFavorCore.NAMESPACE, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("tooltip.ars_nouveau.sorting_2", "Creative Tab");
        add("message.milf.team_advancement.members", "Team members:");
        add("key.categories.milf", "MI:Lost Favor");
        add("key.milf.use_pouch", "Use Slotted Time Accelerator");
        add("key.milf.toggle_pouch_hud", "Toggle Time Accelerator HUD");
        add("curios.identifier.time_sand_pouch", "Time Accelerator");
        add("tooltip.milf.ode_to_living_animals", "§5- Your attacks can't deal damage to §6protected§5 animals.");
        add("tooltip.milf.ode_to_living_revoke", "§5Attack with this item to revoke protection");
        add("tooltip.milf.ode_to_living_kind", "§5from this kind of animal.");
        add("tooltip.milf.ode_to_living_use", "§dUse to appease animals and grant protective effects.");
        add("tooltip.milf.ode_to_living_reset", "§8Sneak-use to clear the protected list.");
        add("message.milf.ode_to_living.reset_done", "Blacklist reset.");
        add("message.milf.ode_to_living.reset_warning", "WARNING: sneak + right click %1$s more time(s) to reset the blacklist (%2$s/%3$s)");
        add("itemGroup.milf.main", "MI:Lost Favor");
        add("milf.artifact.strike", "Strike the sphere in time with its pulse [%s]");
        add("item.milf.sealed_gear", "Sealed Gear");
        add("item.milf.sealed_gear.weapon", "Sealed Weapon");
        add("item.milf.sealed_gear.armor", "Sealed Armor");
        add("item.milf.sealed_gear.tool", "Sealed Tool");
        add("item.milf.sealed_gear.tooltip", "Holds three items. You can only keep one.");
        add("item.milf.sealed_gear.cost", "Use to open: %s");
        add("item.milf.sealed_gear.paid", "Paid for. Use to choose.");
        add("item.milf.sealed_gear.choose", "Take one. The rest will crumble.");
        add("item.milf.faded_tome", "Faded Tome");
        add("item.milf.faded_tome.weapon", "Faded Tome of Weapons");
        add("item.milf.faded_tome.armor", "Faded Tome of Armor");
        add("item.milf.faded_tome.tool", "Faded Tome of Tools");
        add("item.milf.faded_tome.any", "Faded Tome");
        add("item.milf.faded_tome.tooltip", "Three enchantments can still be made out. The ink will only hold one.");
        add("item.milf.faded_tome.cost", "Use on an enchanting table: %s");
        add("item.milf.faded_tome.paid", "Paid for. Use on an enchanting table to choose.");
        add("item.milf.faded_tome.choose", "Restore one. The rest will fade away.");
        add("item.milf.faded_tome.needs_table", "The letters are too faint. An enchanting table might bring them out.");
        add("milf.sealed.levels", "%s levels");
        add("milf.sealed.cannot_pay", "You need %s");
        add("item.milf.ritual_knife", "Ritual Knife");
        add("item.milf.ritual_knife.arthana", "Arthana");
        add("item.milf.ritual_knife.arthana.power", "Beasts yield rare trophies to it");
        add("item.milf.ritual_knife.athame", "Athame");
        add("item.milf.ritual_knife.athame.power", "Bites deeper into undead and ender, finds hidden plants");
        add("item.milf.ritual_knife.hallowed", "Hallowed Athame");
        add("item.milf.ritual_knife.hallowed.power", "Burns the undead, mends you with every kill");
        add("item.milf.ritual_knife.defiled", "Defiled Athame");
        add("item.milf.ritual_knife.defiled.power", "Finishes the wounded for a drop of your blood");
        add("item.milf.crimson_veil_elixir", "Crimson Veil Elixir");
        add("item.milf.crimson_veil_vial", "Crimson Veil Vial");
        add("item.milf.crimson_veil_vial.tooltip", "It thirsts for blood drawn by a blade that has chosen its master");
        add("item.milf.crimson_veil_vial.usage", "Vial in the off hand, ritual knife in the main hand, hold use");
        add("item.milf.crimson_veil_vial.undecided", "The blade serves no one yet. The brew does not stir");
        add("item.milf.crimson_veil_vial.too_weak", "You have too little blood left");
        addBlock(MILFBlocks.PHANTOM_PLUSH, "White_Phant0m Plushie");
        addConfigTranslations();
    }

    private void addConfigTranslations() {
        add("milfcore.configuration.title", "%s Configuration");
        add("milfcore.configuration.section.milfcore.client.toml", "Client Settings");
        add("milfcore.configuration.section.milfcore.client.toml.title", "%s Client Settings");
        add("milfcore.configuration.section.milfcore.common.toml", "Common Settings");
        add("milfcore.configuration.section.milfcore.common.toml.title", "%s Common Settings");

        addConfig("temporalPouchHud", "Temporal Pouch HUD", "Show the stored-time HUD for the fullest Temporal Pouch.");
        addConfig("arsLecternDisableSearchAutofocus", "No Lectern Search Focus", "Open the Ars Nouveau storage lectern without focusing its search box.");
        addConfig("arsLecternCloseOnInventoryKey", "Lectern Inventory Close", "Close the Ars Nouveau storage lectern with the inventory key while its search box is not focused.");
        addConfig("apothicSearchDisableAutofocus", "No Apothic Search Focus", "Open the Apotheosis gem case and the Apothic Enchanting library without focusing their search box. The inventory key closes them while the box is not focused.");
        addConfig("malumCodexFillScreen", "Malum Codex Fill Screen", "Expand the Malum Encyclopedia Arcana progression map (and the Gaze and Dreadful Curses maps) to fill the window.");

        addConfig("clavis_apotheosis", "Apotheosis Locks", "Clavis lock difficulty multipliers for Apotheosis loot. The item value is multiplied by these numbers.");
        addConfig("rarity", "Gear Rarity", "Affixed gear, by Apotheosis rarity.");
        addConfig("uncommon", "Uncommon", "Lock difficulty multiplier for uncommon affixed gear.");
        addConfig("rare", "Rare", "Lock difficulty multiplier for rare affixed gear.");
        addConfig("epic", "Epic", "Lock difficulty multiplier for epic affixed gear.");
        addConfig("mythic", "Mythic", "Lock difficulty multiplier for mythic affixed gear.");
        addConfig("purity", "Gem Purity", "Gems, by purity.");
        addConfig("chipped", "Chipped", "Lock difficulty multiplier for chipped gems.");
        addConfig("flawed", "Flawed", "Lock difficulty multiplier for flawed gems.");
        addConfig("normal", "Normal", "Lock difficulty multiplier for normal gems.");
        addConfig("flawless", "Flawless", "Lock difficulty multiplier for flawless gems.");
        addConfig("perfect", "Perfect", "Lock difficulty multiplier for perfect gems.");

        addConfig("faded_tomes", "Faded Tomes", "Faded tomes, which replace enchanted books found in loot.");
        addConfig("enchantment_blacklist", "Enchantment Blacklist", "Enchantments that a faded tome never offers. Ids (minecraft:mending) or tags (#minecraft:treasure).");
    }

    private void addConfig(String key, String name, String tooltip) {
        add("milfcore.configuration." + key, name);
        add("milfcore.configuration." + key + ".tooltip", tooltip);
    }
}
