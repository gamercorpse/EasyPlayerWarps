package com.gamercorpse.easyplayerwarps.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    private static final Pattern BRACE_HEX_PATTERN = Pattern.compile("\\{#([A-Fa-f0-9]{6})}");
    private static final Pattern AMPERSAND_HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private ColorUtil() {
    }

    public static Component color(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }

        String translated = translateLegacyToMiniMessage(input);
        return MINI_MESSAGE.deserialize(translated);
    }

    public static String colorless(String input) {
        if (input == null) {
            return "";
        }

        return input;
    }

    public static String legacy(String input) {
        if (input == null) {
            return "";
        }

        return LegacyComponentSerializer.legacySection().serialize(color(input));
    }

    public static Component legacyOnly(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }

        return LEGACY_AMPERSAND.deserialize(input);
    }

    private static String translateLegacyToMiniMessage(String input) {
        String output = input;

        Matcher braceHexMatcher = BRACE_HEX_PATTERN.matcher(output);
        StringBuffer braceBuffer = new StringBuffer();

        while (braceHexMatcher.find()) {
            braceHexMatcher.appendReplacement(braceBuffer, "<#" + braceHexMatcher.group(1) + ">");
        }

        braceHexMatcher.appendTail(braceBuffer);
        output = braceBuffer.toString();

        Matcher ampersandHexMatcher = AMPERSAND_HEX_PATTERN.matcher(output);
        StringBuffer ampersandBuffer = new StringBuffer();

        while (ampersandHexMatcher.find()) {
            ampersandHexMatcher.appendReplacement(ampersandBuffer, "<#" + ampersandHexMatcher.group(1) + ">");
        }

        ampersandHexMatcher.appendTail(ampersandBuffer);
        output = ampersandBuffer.toString();

        output = output
                .replace("&0", "<black>")
                .replace("&1", "<dark_blue>")
                .replace("&2", "<dark_green>")
                .replace("&3", "<dark_aqua>")
                .replace("&4", "<dark_red>")
                .replace("&5", "<dark_purple>")
                .replace("&6", "<gold>")
                .replace("&7", "<gray>")
                .replace("&8", "<dark_gray>")
                .replace("&9", "<blue>")
                .replace("&a", "<green>")
                .replace("&b", "<aqua>")
                .replace("&c", "<red>")
                .replace("&d", "<light_purple>")
                .replace("&e", "<yellow>")
                .replace("&f", "<white>")
                .replace("&k", "<obfuscated>")
                .replace("&l", "<bold>")
                .replace("&m", "<strikethrough>")
                .replace("&n", "<underlined>")
                .replace("&o", "<italic>")
                .replace("&r", "<reset>");

        output = output
                .replace("&A", "<green>")
                .replace("&B", "<aqua>")
                .replace("&C", "<red>")
                .replace("&D", "<light_purple>")
                .replace("&E", "<yellow>")
                .replace("&F", "<white>")
                .replace("&K", "<obfuscated>")
                .replace("&L", "<bold>")
                .replace("&M", "<strikethrough>")
                .replace("&N", "<underlined>")
                .replace("&O", "<italic>")
                .replace("&R", "<reset>");

        return output;
    }
}