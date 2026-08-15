package dev.drygo.sulfurlab.sulfur.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Syntax;
import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.config.ConfigManager;
import dev.drygo.sulfurlab.sulfur.manager.SulfurData;
import dev.drygo.sulfurlab.sulfur.manager.SulfurManager;
import dev.drygo.sulfurlab.utils.ChatUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.SulfurCube;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@CommandAlias("sulfurlab|slab")
@CommandPermission("sulfurlab.sulfur")
public class SulfurCommand extends BaseCommand {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static final Map<String, BukkitTask> glowTasks = new HashMap<>();

    @Subcommand("new")
    @Syntax("[name] [-b/-f/-a value] [-i blockId]")
    @CommandCompletion("@sulfurflags")
    public void onNew(Player sender, String[] args) {
        // No name (or first token is a flag) -> auto-generate one.
        boolean autoName = args.length == 0 || args[0].startsWith("-");
        String name = autoName ? SulfurManager.generateName() : args[0];
        int flagStart = autoName ? 0 : 1;

        if (!autoName && SulfurManager.exists(name)) {
            send(sender, "sulfur.create.exists", "%name%", name);
            return;
        }

        SulfurData data = new SulfurData();
        for (int i = flagStart; i < args.length; i++) {
            String flag = args[i].toLowerCase();
            if (!flag.startsWith("-")) {
                send(sender, "sulfur.create.usage");
                return;
            }
            if (i + 1 >= args.length) {
                send(sender, "sulfur.create.missing_flag", "%flag%", args[i]);
                return;
            }
            String value = args[++i];
            switch (flag) {
                case "-b": {
                    Double v = parseDouble(sender, value);
                    if (v == null) return;
                    data.bounciness = v;
                    break;
                }
                case "-f": {
                    Double v = parseDouble(sender, value);
                    if (v == null) return;
                    data.friction = v;
                    break;
                }
                case "-a": {
                    Double v = parseDouble(sender, value);
                    if (v == null) return;
                    data.airDrag = v;
                    break;
                }
                case "-i": {
                    String block = parseBlock(sender, value);
                    if (block == null) return;
                    data.blockId = block;
                    break;
                }
                default:
                    send(sender, "sulfur.create.unknown_flag", "%flag%", args[i - 1]);
                    return;
            }
        }

        SulfurCube cube = SulfurManager.create(name, sender.getLocation(), data);
        playCreateEffects(sender, cube.getLocation());
        send(sender, "sulfur.create.success", "%name%", name);
    }

    @Subcommand("editor")
    @CommandCompletion("@sulfurs")
    public void onEditor(CommandSender sender, String name) {
        send(sender, "sulfur.editor.soon", "%name%", name);
    }

    @Subcommand("list")
    public void onList(CommandSender sender) {
        Set<String> names = SulfurManager.names();
        if (names.isEmpty()) {
            send(sender, "sulfur.list.empty");
            return;
        }
        send(sender, "sulfur.list.header", "%count%", String.valueOf(names.size()));
        for (String name : names) {
            SulfurData d = SulfurManager.getData(name);
            String line = render(sender, "sulfur.list.entry",
                    "%name%", name,
                    "%status%", statusText(name),
                    "%world%", d.world == null ? "?" : d.world,
                    "%x%", String.valueOf(Math.round(d.x)),
                    "%y%", String.valueOf(Math.round(d.y)),
                    "%z%", String.valueOf(Math.round(d.z)),
                    "%bounciness%", SulfurManager.format(d.bounciness),
                    "%friction%", SulfurManager.format(d.friction),
                    "%airdrag%", SulfurManager.format(d.airDrag),
                    "%block%", d.blockId == null ? "none" : d.blockId);
            // Click an entry to teleport to that cube.
            Component entry = LEGACY.deserialize(line)
                    .clickEvent(ClickEvent.runCommand("/sulfurlab tp " + name))
                    .hoverEvent(HoverEvent.showText(Component.text("Click to teleport to " + name)));
            sender.sendMessage(entry);
        }
    }

    @Subcommand("info")
    @Syntax("<name>")
    @CommandCompletion("@sulfurs")
    public void onInfo(CommandSender sender, String name) {
        if (!require(sender, name)) return;
        SulfurData d = SulfurManager.getData(name);
        send(sender, "sulfur.info.header", "%name%", name, "%status%", statusText(name));
        infoLine(sender, "Location", (d.world == null ? "?" : d.world)
                + " " + Math.round(d.x) + ", " + Math.round(d.y) + ", " + Math.round(d.z));
        infoLine(sender, "Bounciness", SulfurManager.format(d.bounciness));
        infoLine(sender, "Friction", SulfurManager.format(d.friction));
        infoLine(sender, "Air drag", SulfurManager.format(d.airDrag));
        infoLine(sender, "Block", d.blockId == null ? "none" : d.blockId);
        infoLine(sender, "Entity", d.uuid == null ? "?" : d.uuid.toString());
    }

    @Subcommand("rename")
    @Syntax("<name> <new>")
    @CommandCompletion("@sulfurs")
    public void onRename(CommandSender sender, String name, String newName) {
        if (!require(sender, name)) return;
        if (SulfurManager.exists(newName)) {
            send(sender, "sulfur.create.exists", "%name%", newName);
            return;
        }
        SulfurManager.rename(name, newName);
        send(sender, "sulfur.rename.success", "%name%", name, "%new%", newName);
    }

    @Subcommand("set")
    @Syntax("<name> <property> <value>")
    @CommandCompletion("@sulfurs bounciness|friction|airdrag @propvalues")
    public void onSet(CommandSender sender, String name, String property, double value) {
        if (!require(sender, name)) return;
        SulfurManager.Property p = SulfurManager.parseProperty(property);
        if (p == null) {
            send(sender, "sulfur.property.invalid", "%property%", property);
            return;
        }
        if (!SulfurManager.inRange(p, value)) {
            send(sender, "sulfur.property.out_of_range",
                    "%property%", p.name().toLowerCase(),
                    "%value%", SulfurManager.format(value),
                    "%min%", SulfurManager.format(SulfurManager.minOf(p)),
                    "%max%", SulfurManager.format(SulfurManager.maxOf(p)));
            return;
        }
        SulfurManager.setProperty(name, p, value);
        send(sender, "sulfur.property.set",
                "%name%", name, "%property%", p.name().toLowerCase(), "%value%", SulfurManager.format(value));
    }

    @Subcommand("unset")
    @Syntax("<name> <property>")
    @CommandCompletion("@sulfurs bounciness|friction|airdrag")
    public void onUnset(CommandSender sender, String name, String property) {
        if (!require(sender, name)) return;
        SulfurManager.Property p = SulfurManager.parseProperty(property);
        if (p == null) {
            send(sender, "sulfur.property.invalid", "%property%", property);
            return;
        }
        double def = SulfurManager.unsetProperty(name, p);
        send(sender, "sulfur.property.unset",
                "%name%", name, "%property%", p.name().toLowerCase(), "%value%", SulfurManager.format(def));
    }

    @Subcommand("block")
    @Syntax("<name> <ID>")
    @CommandCompletion("@sulfurs @blocks")
    public void onBlock(CommandSender sender, String name, String id) {
        if (!require(sender, name)) return;
        String block = parseBlock(sender, id);
        if (block == null) return;
        SulfurManager.setBlock(name, block);
        send(sender, "sulfur.block.set", "%name%", name, "%block%", block);
    }

    @Subcommand("kill")
    @Syntax("<name/@all>")
    @CommandCompletion("@killtargets")
    public void onKill(CommandSender sender, String target) {
        if (target.equalsIgnoreCase("@all")) {
            int n = SulfurManager.removeAll(true);
            send(sender, "sulfur.kill.all", "%count%", String.valueOf(n));
            return;
        }
        if (!require(sender, target)) return;
        SulfurManager.remove(target, true);
        send(sender, "sulfur.kill.one", "%name%", target);
    }

    @Subcommand("tp")
    @Syntax("<name>")
    @CommandCompletion("@sulfurs")
    public void onTp(Player sender, String name) {
        if (!require(sender, name)) return;
        SulfurCube cube = SulfurManager.getEntity(name);
        if (cube != null) {
            sender.teleport(cube.getLocation());
            send(sender, "sulfur.teleport.to", "%name%", name);
            return;
        }
        // Entity not loaded: fall back to its last known location.
        Location last = SulfurManager.getData(name).getLocation();
        if (last == null) {
            send(sender, "sulfur.common.entity_lost", "%name%", name);
            return;
        }
        sender.teleport(last);
        send(sender, "sulfur.teleport.to_last", "%name%", name);
    }

    @Subcommand("tphere")
    @Syntax("<name>")
    @CommandCompletion("@sulfurs")
    public void onTpHere(Player sender, String name) {
        SulfurCube cube = requireEntity(sender, name);
        if (cube == null) return;
        cube.teleport(sender.getLocation());
        SulfurData data = SulfurManager.getData(name);
        if (data != null) {
            data.setLocation(sender.getLocation());
            SulfurManager.save();
        }
        send(sender, "sulfur.teleport.here", "%name%", name);
    }

    @Subcommand("glow")
    @Syntax("<name> [seconds]")
    @CommandCompletion("@sulfurs")
    public void onGlow(CommandSender sender, String name, @Default("30") int seconds) {
        SulfurCube cube = requireEntity(sender, name);
        if (cube == null) return;

        // Cancel any pending glow-off timer for this cube first.
        BukkitTask previous = glowTasks.remove(name);
        if (previous != null) previous.cancel();

        // 0 (or less) turns glow off.
        if (seconds <= 0) {
            cube.setGlowing(false);
            send(sender, "sulfur.glow.off", "%name%", name);
            return;
        }
        cube.setGlowing(true);
        SulfurLab plugin = SulfurLab.getInstance();
        BukkitTask task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            glowTasks.remove(name);
            SulfurCube live = SulfurManager.getEntity(name);
            if (live != null) live.setGlowing(false);
        }, (long) seconds * 20L);
        glowTasks.put(name, task);
        send(sender, "sulfur.glow.on", "%name%", name, "%seconds%", String.valueOf(seconds));
    }

    private String statusText(String name) {
        return SulfurManager.getEntity(name) != null
                ? ChatUtils.formatColor("#a0ff72online")
                : ChatUtils.formatColor("#FB7185not loaded");
    }

    private void infoLine(CommandSender sender, String label, String value) {
        send(sender, "sulfur.info.line", "%label%", label, "%value%", value);
    }

    private boolean require(CommandSender sender, String name) {
        if (!SulfurManager.exists(name)) {
            send(sender, "sulfur.common.not_found", "%name%", name);
            return false;
        }
        return true;
    }

    private SulfurCube requireEntity(CommandSender sender, String name) {
        if (!require(sender, name)) return null;
        SulfurCube cube = SulfurManager.getEntity(name);
        if (cube == null) {
            send(sender, "sulfur.common.entity_lost", "%name%", name);
            return null;
        }
        return cube;
    }

    private Double parseDouble(CommandSender sender, String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            send(sender, "sulfurlab.error.invalid_number", "{num}", value);
            return null;
        }
    }

    private String parseBlock(CommandSender sender, String id) {
        Material material = Material.matchMaterial(id);
        if (material == null || !material.isBlock()) {
            send(sender, "sulfur.block.invalid", "%block%", id);
            return null;
        }
        NamespacedKey key = material.getKey();
        return key.toString();
    }

    private void playCreateEffects(Player player, Location loc) {
        if (ConfigManager.soundsEnabled()) {
            player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 0.4f, 1.2f);
        }
        if (ConfigManager.particlesEnabled() && loc.getWorld() != null) {
            loc.getWorld().spawnParticle(
                    Particle.GEYSER,
                    loc.clone().add(0, 0.5, 0),
                    15, 0.3, 0.3, 0.3, 0.0,
                    new Particle.Geyser(4)
            );
        }
    }

    private String render(CommandSender sender, String path, String... replacements) {
        Player player = sender instanceof Player ? (Player) sender : null;
        String message = ChatUtils.getMessage(path, player);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            message = message.replace(replacements[i], replacements[i + 1]);
        }
        return message;
    }

    private void send(CommandSender sender, String path, String... replacements) {
        sender.sendMessage(render(sender, path, replacements));
    }
}
