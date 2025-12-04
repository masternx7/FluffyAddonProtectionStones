package dev.fluffyworld.fluffyAddonProtectionStones.util;

import dev.fluffyworld.fluffyAddonProtectionStones.FluffyAddonProtectionStones;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageUtil {
    private static FluffyAddonProtectionStones plugin;
    private static FileConfiguration messagesConfig;
    private static File messagesFile;

    public static void init(FluffyAddonProtectionStones pluginInstance) {
        plugin = pluginInstance;
        loadMessages();
    }

    public static void loadMessages() {
        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public static void reload() {
        loadMessages();
    }

    public static String color(String message) {
        if (message == null)
            return "";

        Pattern hexPattern1 = Pattern.compile("<#([A-Fa-f0-9]{6})>");
        Matcher matcher1 = hexPattern1.matcher(message);
        while (matcher1.find()) {
            String hexCode = matcher1.group(1);
            String replacement = ChatColor.of("#" + hexCode).toString();
            message = message.replace("<#" + hexCode + ">", replacement);
        }

        Pattern hexPattern2 = Pattern.compile("&#([A-Fa-f0-9]{6})");
        Matcher matcher2 = hexPattern2.matcher(message);
        while (matcher2.find()) {
            String hexCode = matcher2.group(1);
            String replacement = ChatColor.of("#" + hexCode).toString();
            message = message.replace("&#" + hexCode, replacement);
        }

        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static String getMessage(String path) {
        return getMessage(path, new HashMap<>());
    }

    public static String getMessage(String path, Map<String, String> replacements) {
        String message = messagesConfig.getString(path, "&cMessage not found: " + path);

        String prefix = messagesConfig.getString("prefix", "&8[&6FluffyAddonProtectionStones&8]&r ");
        message = message.replace("{prefix}", prefix);

        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return color(message);
    }

    public static String getRaw(String path) {
        return messagesConfig.getString(path, "");
    }

    public static void sendMessage(Player player, String path) {
        sendMessage(player, path, new HashMap<>());
    }

    public static void sendMessage(Player player, String path, Map<String, String> replacements) {
        player.sendMessage(getMessage(path, replacements));
    }

}