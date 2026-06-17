package dev.drygo.sulfurlab.update;

import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.utils.ChatUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;

public class UpdateNotifyListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) return;

        SulfurLab plugin = SulfurLab.getInstance();
        if (!plugin.getConfig().getBoolean("update-checker.notify-ops", true)) return;

        List<String> message = List.of(
                "%prefix% #ffe94f&lA new update is available!",
                " #7C8A8F∙ #8a9ba1Current: #ffffff%current% #7C8A8F→ #8a9ba1Latest: #a0ff72%latest%",
                " #7C8A8F∙ #7ea4edhttps://modrinth.com/plugin/sulfurlab"
        );

        UpdateManager.getAvailable().ifPresent(latest -> {
            for (String line : message) {
                player.sendMessage(
                        ChatUtils.formatColor(
                                line.replace("%current%", plugin.getDescription().getVersion())
                                        .replace("%latest%", latest)
                                        .replace("%prefix%", ChatUtils.getPrefix())
                        )
                );
            }
        });
    }
}