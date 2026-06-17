package dev.drygo.sulfurlab.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.utils.ChatUtils;
import org.bukkit.command.CommandSender;

import java.util.List;

@CommandAlias("sulfurlab|slab")
@CommandPermission("sulfurlab.admin")
public class SulfurLabCommand extends BaseCommand {

    @Default
    @Subcommand("help")
    public void onHelp(CommandSender sender) {
        List<String> lines = List.of(
                "",
                " #FFF580&lSulfur#E3FAFF&lLab #7C8A8F∙  #fff9bd&lᴄᴏᴍᴍᴀɴᴅs",
                " #7C8A8F&m                                          &r",
                " #7C8A8F∙ #fff9bd/sulfurlab new [name] [-b/-f/-a/-i] [value/ID] #8a9ba1- #fffcdbCreate a new Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab list #8a9ba1- #fffcdbLists all Sulfur Cubes.",
                " #7C8A8F∙ #fff9bd/sulfurlab info <name> #8a9ba1- #fffcdbShows details of a Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab editor <name> #8a9ba1- #fffcdbOpens the cube editor.",
                " #7C8A8F∙ #fff9bd/sulfurlab set <name> <property> <value> #8a9ba1- #fffcdbSets a property for the Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab unset <name> <property> #8a9ba1- #fffcdbReturns a property to default value.",
                " #7C8A8F∙ #fff9bd/sulfurlab block <name> <ID> #8a9ba1- #fffcdbSets the block of the Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab rename <name> <new> #8a9ba1- #fffcdbRenames a Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab kill <name/@all> #8a9ba1- #fffcdbKills the Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab tp <name> #8a9ba1- #fffcdbTeleports you to the Sulfur Cube.",
                " #7C8A8F∙ #fff9bd/sulfurlab tphere <name> #8a9ba1- #fffcdbTeleports the Sulfur Cube to you.",
                " #7C8A8F∙ #fff9bd/sulfurlab glow <name> [seconds] #8a9ba1- #fffcdbGlows the Sulfur Cube (0 = off).",
                " #7C8A8F∙ #fff9bd/sulfurlab help #8a9ba1- #fffcdbShows this help message.",
                " #7C8A8F∙ #fff9bd/sulfurlab reload #8a9ba1- #fffcdbReloads plugin configuration.",
                "");

        for (String line : lines) {
            sender.sendMessage(ChatUtils.formatColor(line));
        }
    }

    @Subcommand("reload")
    @CommandPermission("sulfurlab.reload")
    public void onReload(CommandSender sender) {
        SulfurLab.reload();
        sender.sendMessage(ChatUtils.getMessage("reload.success", null));
    }
}
