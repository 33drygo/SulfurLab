package dev.drygo.sulfurlab;

import co.aikar.commands.PaperCommandManager;
import dev.drygo.sulfurlab.command.CommandMessages;
import dev.drygo.sulfurlab.command.SulfurLabCommand;
import dev.drygo.sulfurlab.config.ConfigManager;
import dev.drygo.sulfurlab.sulfur.command.SulfurCommand;
import dev.drygo.sulfurlab.sulfur.listener.SulfurListener;
import dev.drygo.sulfurlab.sulfur.manager.SulfurManager;
import dev.drygo.sulfurlab.update.UpdateManager;
import dev.drygo.sulfurlab.update.UpdateNotifyListener;
import dev.drygo.sulfurlab.utils.ChatUtils;
import dev.drygo.sulfurlab.utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class SulfurLab extends JavaPlugin {
    private static SulfurLab instance;
    private static PaperCommandManager commandManager;

    @Override
    public void onEnable() {
        instance = this;
        ConfigManager.init(this);
        ChatUtils.init(this);
        ConfigManager.reloadAll();

        commandManager = new PaperCommandManager(this);
        CommandMessages.setup();

        initManagers();
        registerCommands();
        registerListeners();

        UpdateManager.check();

        LogsUtils.sendStartupMessage();
    }

    @Override
    public void onDisable() {
        SulfurManager.save();
        LogsUtils.sendShutdownMessage();
    }

    private void registerCommands() {
        var completions = commandManager.getCommandCompletions();
        completions.registerCompletion("sulfurs", c -> SulfurManager.names());
        completions.registerCompletion("killtargets", c -> SulfurManager.killTargets());
        completions.registerCompletion("blocks", c -> SulfurManager.blockCompletions());
        completions.registerStaticCompletion("sulfurflags", java.util.Arrays.asList("-b", "-f", "-a", "-i"));
        // Value hints (default/min/max) for the property already typed in /set.
        completions.registerCompletion("propvalues", c -> {
            for (String arg : c.getArgs()) {
                SulfurManager.Property p = SulfurManager.parseProperty(arg);
                if (p != null) return SulfurManager.valueSuggestions(p);
            }
            return java.util.Collections.emptyList();
        });

        commandManager.registerCommand(new SulfurLabCommand());
        commandManager.registerCommand(new SulfurCommand());
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new SulfurListener(), this);
        getServer().getPluginManager().registerEvents(new UpdateNotifyListener(), this);
    }

    private void initManagers() {
        SulfurManager.init();
    }

    public static void reload() {
        ConfigManager.reloadAll();
        CommandMessages.setup();
        SulfurManager.reload();
    }

    public static SulfurLab getInstance() { return instance; }
    public static PaperCommandManager getCommandManager() { return commandManager; }
}
