package dev.drygo.sulfurlab.utils;

import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.config.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatUtils {
    private static SulfurLab plugin;
    public static String prefix;

    public static void init(SulfurLab plugin) {
        ChatUtils.plugin = plugin;
    }

    // Translates hex (#RRGGBB) and legacy '&' codes.
    public static String formatColor(String message) {
        message = replaceHexColors(message);
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    private static String replaceHexColors(String message) {
        Matcher matcher = Pattern.compile("#([A-Fa-f0-9]{6})").matcher(message);
        StringBuilder buffer = new StringBuilder();
        while (matcher.find()) {
            StringBuilder color = new StringBuilder("&x");
            for (char c : matcher.group(1).toCharArray()) color.append("&").append(c);
            matcher.appendReplacement(buffer, color.toString());
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    // Reads messages.yml, resolves %player%/%prefix% and color.
    public static String getMessage(String path, Player player) {
        String message = ConfigManager.getMessageConfig().isList(path)
                ? String.join("\n", ConfigManager.getMessageConfig().getStringList(path))
                : ConfigManager.getMessageConfig().getString(path);

        if (message == null || message.isEmpty()) {
            plugin.getLogger().warning("[WARNING] Message not found: " + path);
            return formatColor("&r" + getPrefix() + " #FF0000&l[ERROR] #FF3535Message not found: " + path);
        }

        message = message.replace("%player%", player != null ? player.getName() : "Unknown");
        message = message.replace("%prefix%", getPrefix());
        return formatColor(message);
    }

    public static String getPrefix() {
        return prefix;
    }

    public static void reloadPrefix() {
        String p = ConfigManager.getMessageConfig().getString("prefix");
        prefix = p != null ? p : formatColor("#FFF580&lSulfurLab &cDefault Prefix &8»&r");
    }
}
