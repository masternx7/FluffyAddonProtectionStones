package dev.fluffyworld.fluffyAddonProtectionStones.command;

import dev.fluffyworld.fluffyAddonProtectionStones.FluffyAddonProtectionStones;
import dev.fluffyworld.fluffyAddonProtectionStones.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class MainCommand implements CommandExecutor, TabCompleter {
    private final FluffyAddonProtectionStones plugin;

    public MainCommand(FluffyAddonProtectionStones plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            showUsage(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload" -> handleReload(sender);
            default -> showUsage(sender);
        }

        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("fluffyps.admin")) {
            sender.sendMessage(MessageUtil.getMessage("no-permission"));
            return;
        }

        plugin.getConfigManager().reload();
        MessageUtil.reload();
        sender.sendMessage(MessageUtil.getMessage("reload-success"));
    }

    private void showUsage(CommandSender sender) {
        sender.sendMessage(MessageUtil.getMessage("command-usage"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("fluffyps.admin")) {
                completions.add("reload");
            }
        }

        String input = args[args.length - 1].toLowerCase();
        completions.removeIf(s -> !s.toLowerCase().startsWith(input));

        return completions;
    }
}
