package dev.drygo.sulfurlab.command;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.MessageKeys;
import co.aikar.commands.MinecraftMessageKeys;
import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.config.ConfigManager;
import dev.drygo.sulfurlab.utils.ChatUtils;

import java.util.Locale;

public final class CommandMessages {

    private CommandMessages() {}

    public static void setup() {
        registerMessages();
        registerNumberContexts();
    }

    private static void registerMessages() {
        var locales = SulfurLab.getCommandManager().getLocales();
        locales.addMessage(Locale.ENGLISH, MessageKeys.ERROR_PREFIX, "{message}");
        locales.addMessage(Locale.ENGLISH, MessageKeys.INVALID_SYNTAX,         acf("error.syntax"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.PERMISSION_DENIED,      acf("error.no_permission"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.NOT_ALLOWED_ON_CONSOLE, acf("error.not_in_game"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.MUST_BE_A_NUMBER,       acf("error.invalid_number"));
        locales.addMessage(Locale.ENGLISH, MinecraftMessageKeys.NO_PLAYER_FOUND_SERVER, acf("error.player_not_online"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.UNKNOWN_COMMAND,        acf("error.unknown_command"));
    }

    // One message on numeric parse failure (no extra usage line).
    private static void registerNumberContexts() {
        var contexts = SulfurLab.getCommandManager().getCommandContexts();
        contexts.registerContext(int.class,     c -> parseInt(c.popFirstArg()));
        contexts.registerContext(Integer.class, c -> parseInt(c.popFirstArg()));
        contexts.registerContext(double.class,  c -> parseDouble(c.popFirstArg()));
        contexts.registerContext(Double.class,  c -> parseDouble(c.popFirstArg()));
        contexts.registerContext(float.class,   c -> parseFloat(c.popFirstArg()));
        contexts.registerContext(Float.class,   c -> parseFloat(c.popFirstArg()));
        contexts.registerContext(long.class,    c -> parseLong(c.popFirstArg()));
        contexts.registerContext(Long.class,    c -> parseLong(c.popFirstArg()));
    }

    private static int parseInt(String s)       { try { return Integer.parseInt(s); } catch (NumberFormatException e) { throw numberError(s); } }
    private static long parseLong(String s)      { try { return Long.parseLong(s);   } catch (NumberFormatException e) { throw numberError(s); } }
    private static double parseDouble(String s)  { try { return Double.parseDouble(s); } catch (NumberFormatException e) { throw numberError(s); } }
    private static float parseFloat(String s)    { try { return Float.parseFloat(s);  } catch (NumberFormatException e) { throw numberError(s); } }

    private static InvalidCommandArgument numberError(String num) {
        return new InvalidCommandArgument(acf("error.invalid_number").replace("{num}", num), false);
    }

    private static String acf(String path) {
        String raw = ConfigManager.getMessageConfig().getString(path, "");
        return ChatUtils.formatColor(raw.replace("%prefix%", ChatUtils.getPrefix()));
    }
}
