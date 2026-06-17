package dev.drygo.sulfurlab.utils;

import dev.drygo.sulfurlab.SulfurLab;
import org.bukkit.Bukkit;

public class LogsUtils {
    public static void sendStartupMessage()  { banner("#a0ff72enabled!"); }
    public static void sendShutdownMessage() { banner("#ff7272disabled!"); }

    private static void banner(String state) {
        var plugin = SulfurLab.getInstance();
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&e&lSulfur&f&lLab " + state));
        console.sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.getPluginMeta().getVersion()));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
}
