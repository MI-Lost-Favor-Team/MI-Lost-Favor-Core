package dev.wp.milfcore.client.compat.ars_nouveau;

import dev.emi.emi.search.EmiSearch;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

public final class LecternSearchTranslation {
    private LecternSearchTranslation() {
    }

    public static @Nullable String fromEmi(String query) {
        List<String> words = new ArrayList<>();
        String prefix = "";
        Matcher matcher = EmiSearch.TOKENS.matcher(query);
        while (matcher.find()) {
            String token = matcher.group();
            if (token.equals("&") || token.equals("-")) {
                continue;
            }
            if (token.startsWith("-") || token.equals("|")) {
                return null;
            }
            String type = "";
            if ("@#$".indexOf(token.charAt(0)) >= 0) {
                type = token.substring(0, 1);
                token = token.substring(1);
            }
            if (token.length() > 1 && token.startsWith("/") && token.endsWith("/")) {
                return null;
            }
            if (token.length() > 1 && token.startsWith("\"") && token.endsWith("\"")) {
                token = token.substring(1, token.length() - 1);
            }
            if (token.isEmpty()) {
                continue;
            }
            if (type.equals("$")) {
                type = "";
            }
            if (!words.isEmpty() && (!type.isEmpty() || !prefix.isEmpty())) {
                return null;
            }
            prefix = type;
            words.add(token);
        }
        return prefix + String.join(" ", words);
    }
}
