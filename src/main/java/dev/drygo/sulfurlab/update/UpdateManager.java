package dev.drygo.sulfurlab.update;

import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.utils.ChatUtils;
import org.bukkit.Bukkit;

import java.util.Optional;

public final class UpdateManager {

    private static volatile Optional<String> available = Optional.empty();

    private UpdateManager() {}

    /** Checks Modrinth once (async) and caches the result. Announces to console if found. */
    public static void check() {
        SulfurLab plugin = SulfurLab.getInstance();
        if (!plugin.getConfig().getBoolean("update-checker.enabled", true)) return;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<String> latest = ModrinthUpdateChecker.latestVersion(plugin.getDescription().getVersion());
            available = latest;
            latest.ifPresent(version -> Bukkit.getScheduler().runTask(plugin, () -> announceConsole(plugin, version)));
        });
    }

    /** The newer version if one is available, otherwise empty. */
    public static Optional<String> getAvailable() {
        return available;
    }

    private static void announceConsole(SulfurLab plugin, String latest) {
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&e&lSulfur&f&lLab &eNew Update Available!"));
        console.sendMessage(ChatUtils.formatColor("&cCurrent Version: &f" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("&aLatest Version: &f" + latest));
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&e&lYou can download it at: &fhttps://modrinth.com/plugin/sulfurlab"));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
}
