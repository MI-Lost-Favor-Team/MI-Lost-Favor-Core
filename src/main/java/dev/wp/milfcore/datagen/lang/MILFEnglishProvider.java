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
        add("milf.artifact.wants", "The sphere hungers:");
        add("itemGroup.milf.main", "MI:Lost Favor");
        addBlock(MILFBlocks.PHANTOM_PLUSH, "White_Phant0m Plushie");
    }
}
