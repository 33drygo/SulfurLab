package dev.drygo.sulfurlab.config;

import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.utils.ChatUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {
    private static SulfurLab plugin;
    private static FileConfiguration messagesConfig;

    public static void init(SulfurLab plugin) { ConfigManager.plugin = plugin; }

    public static void reloadAll() {
        loadConfig();
        reloadMessages();
        ChatUtils.reloadPrefix();
    }

    public static void loadConfig() {
        try {
            plugin.saveDefaultConfig();
            plugin.reloadConfig();
            plugin.getLogger().info("config.yml loaded.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed loading config.yml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void reloadMessages() {
        try {
            File file = new File(plugin.getDataFolder(), "messages.yml");
            if (!file.exists()) plugin.saveResource("messages.yml", false);
            messagesConfig = YamlConfiguration.loadConfiguration(file);
            plugin.getLogger().info("messages.yml loaded.");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load messages.yml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static FileConfiguration getMessageConfig() { return messagesConfig; }

    public static boolean soundsEnabled() {
        return plugin.getConfig().getBoolean("effects.sounds", true);
    }

    public static boolean particlesEnabled() {
        return plugin.getConfig().getBoolean("effects.particles", true);
    }
}
