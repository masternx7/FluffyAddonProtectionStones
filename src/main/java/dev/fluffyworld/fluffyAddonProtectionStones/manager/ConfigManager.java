package dev.fluffyworld.fluffyAddonProtectionStones.manager;

import dev.fluffyworld.fluffyAddonProtectionStones.FluffyAddonProtectionStones;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ConfigManager {
    private final FluffyAddonProtectionStones plugin;
    private FileConfiguration config;

    public ConfigManager(FluffyAddonProtectionStones plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public List<String> getAllowedWorlds() {
        return config.getStringList("allowed-worlds");
    }

    public List<String> getAllowedAliases() {
        return config.getStringList("allowed-aliases");
    }

    public boolean isDebug() {
        return config.getBoolean("debug", false);
    }

    public boolean isWorldAllowed(String worldName) {
        List<String> allowedWorlds = getAllowedWorlds();
        return allowedWorlds != null && allowedWorlds.contains(worldName);
    }

    public boolean isAliasAllowed(String alias) {
        List<String> allowedAliases = getAllowedAliases();
        if (allowedAliases == null || allowedAliases.isEmpty()) {
            return false;
        }
        return allowedAliases.contains(alias);
    }
}
