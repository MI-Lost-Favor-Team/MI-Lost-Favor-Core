package dev.wp.milfcore.datagen.lang;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class MILFAnimusEnglishProvider extends LanguageProvider {
    public MILFAnimusEnglishProvider(PackOutput output) {
        super(output, "animusnv", "en_us");
    }

    @Override
    protected void addTranslations() {
        add("book.animusnv.guide.compatibility.arcane_rune.placement.text", "Place this rune in your [#](8B0000)Ara Vitae[#]() structure just like any other rune. It stores up to 1000 Source internally and draws what it needs from nearby Source Jars.\\\n\\\nCrafted using a [#](8B0000)Blank Rune[#]() at the center, any Stone in corners, [#](8B0000)Tabula Rasa[#]() top and bottom, and [#](8B0000)Source Gems[#]() on the sides.");
        add("book.animusnv.guide.compatibility.arcane_rune.linking.text", "The Arcane Rune needs no linking. Whenever its internal Source runs low, it draws the missing amount from [#](8B0000)Source Jars[#]() within 10 blocks:\n\n- Place one or more Source Jars near the rune\n\n- A [#](8B0000)Source Relay[#]() can still feed the rune directly\n\n- The rune can hold up to 1000 Source at a time\\\n\\\nIf no jar in range holds enough Source, the rune is unpowered.");
    }
}
