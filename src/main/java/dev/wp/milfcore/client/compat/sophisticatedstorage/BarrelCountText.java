package dev.wp.milfcore.client.compat.sophisticatedstorage;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.p3pp3rf1y.sophisticatedcore.util.CountAbbreviator;

import java.util.HashMap;
import java.util.Map;

public final class BarrelCountText {
    private static final int LIMIT = 4096;
    private static final Long2ObjectOpenHashMap<String> ABBREVIATED = new Long2ObjectOpenHashMap<>();
    private static final Map<Style, Map<String, FormattedCharSequence>> ORDERED = new HashMap<>();
    private static Language language;

    private BarrelCountText() {
    }

    public static String abbreviate(int count, int maxLength) {
        long key = (long) count << 8 | maxLength;
        String text = ABBREVIATED.get(key);
        if (text == null) {
            if (ABBREVIATED.size() >= LIMIT) ABBREVIATED.clear();
            text = CountAbbreviator.abbreviate(count, maxLength);
            ABBREVIATED.put(key, text);
        }
        return text;
    }

    public static FormattedCharSequence ordered(Component component) {
        Language current = Language.getInstance();
        if (current != language) {
            ORDERED.clear();
            language = current;
        }
        Map<String, FormattedCharSequence> byText = ORDERED.get(component.getStyle());
        if (byText == null) {
            byText = new HashMap<>();
            ORDERED.put(component.getStyle(), byText);
        }
        String text = component.getString();
        FormattedCharSequence sequence = byText.get(text);
        if (sequence == null) {
            if (byText.size() >= LIMIT) byText.clear();
            sequence = component.getVisualOrderText();
            byText.put(text, sequence);
        }
        return sequence;
    }
}
