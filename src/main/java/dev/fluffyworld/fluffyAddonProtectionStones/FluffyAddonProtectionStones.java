package dev.fluffyworld.fluffyAddonProtectionStones;

import dev.fluffyworld.fluffyAddonProtectionStones.command.MainCommand;
import dev.fluffyworld.fluffyAddonProtectionStones.listener.BlockPlaceListener;
import dev.fluffyworld.fluffyAddonProtectionStones.manager.ConfigManager;
import dev.fluffyworld.fluffyAddonProtectionStones.util.MessageUtil;
import org.bukkit.plugin.java.JavaPlugin;

public final class FluffyAddonProtectionStones extends JavaPlugin {
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        MessageUtil.init(this);

        configManager = new ConfigManager(this);
        MainCommand command = new MainCommand(this);
        getCommand("fluffyps").setExecutor(command);
        getCommand("fluffyps").setTabCompleter(command);
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);

        getLogger().info("FluffyAddonProtectionStones has been enabled!");
        getLogger().info("Allowed worlds: " + configManager.getAllowedWorlds());
        getLogger().info("Allowed aliases: " + configManager.getAllowedAliases());
    }

    @Override
    public void onDisable() {
        getLogger().info("FluffyAddonProtectionStones has been disabled!");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
