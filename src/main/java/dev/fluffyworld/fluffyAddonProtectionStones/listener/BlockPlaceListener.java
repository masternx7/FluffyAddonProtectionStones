package dev.fluffyworld.fluffyAddonProtectionStones.listener;

import dev.espi.protectionstones.BlockHandler;
import dev.espi.protectionstones.PSProtectBlock;
import dev.espi.protectionstones.ProtectionStones;
import dev.fluffyworld.fluffyAddonProtectionStones.FluffyAddonProtectionStones;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BlockPlaceListener implements Listener {
    private final FluffyAddonProtectionStones plugin;
    
    private final Map<UUID, BypassData> bypassPlayers = new ConcurrentHashMap<>();

    public BlockPlaceListener(FluffyAddonProtectionStones plugin) {
        this.plugin = plugin;
    }

    private static class BypassData {
        final PSProtectBlock protectBlock;
        final long timestamp;
        final Material originalMaterial;

        BypassData(PSProtectBlock protectBlock, Material originalMaterial) {
            this.protectBlock = protectBlock;
            this.timestamp = System.currentTimeMillis();
            this.originalMaterial = originalMaterial;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 5000;
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlaceLowest(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemInHand();
        Block block = event.getBlock();

        PSProtectBlock protectBlock = ProtectionStones.getBlockOptions(item);
        if (protectBlock == null) {
            return;
        }

        String worldName = block.getWorld().getName();
        if (!plugin.getConfigManager().isWorldAllowed(worldName)) {
            if (plugin.getConfigManager().isDebug()) {
                plugin.getLogger().info("[Debug] World " + worldName + " is not in allowed-worlds list");
            }
            return;
        }

        String alias = protectBlock.alias;
        if (alias == null || !plugin.getConfigManager().isAliasAllowed(alias)) {
            if (plugin.getConfigManager().isDebug()) {
                plugin.getLogger().info("[Debug] Alias " + alias + " is not in allowed-aliases list");
            }
            return;
        }

        bypassPlayers.entrySet().removeIf(entry -> entry.getValue().isExpired());

        bypassPlayers.put(player.getUniqueId(), new BypassData(protectBlock, event.getBlockReplacedState().getType()));

        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("[Debug] Added bypass for " + player.getName() + " with alias " + alias);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    public void onBlockPlaceMonitor(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        Block block = event.getBlock();

        BypassData bypassData = bypassPlayers.remove(playerId);
        if (bypassData == null || bypassData.isExpired()) {
            return;
        }

        PSProtectBlock protectBlock = bypassData.protectBlock;

        if (!event.isCancelled()) {
            if (plugin.getConfigManager().isDebug()) {
                plugin.getLogger().info("[Debug] Event not cancelled, PS handles it for " + player.getName());
            }
            return;
        }
        event.setCancelled(false);

        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("[Debug] Uncancelled BlockPlaceEvent for " + player.getName());
        }

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            try {
                boolean success = BlockHandler.createPSRegion(player, block.getLocation(), protectBlock);
                
                if (success) {
                    if (plugin.getConfigManager().isDebug()) {
                        plugin.getLogger().info("[Debug] Created PS region for " + player.getName() + " at " + block.getLocation());
                    }
                } else {
                    block.setType(Material.AIR);
                    ItemStack psItem = protectBlock.createItem();
                    player.getInventory().addItem(psItem);
                    
                    if (plugin.getConfigManager().isDebug()) {
                        plugin.getLogger().info("[Debug] Failed to create PS region for " + player.getName() + ", returned item");
                    }
                }
            } catch (Exception e) {
                block.setType(Material.AIR);
                
                ItemStack psItem = protectBlock.createItem();
                player.getInventory().addItem(psItem);
                
                plugin.getLogger().warning("Error creating PS region: " + e.getMessage());
                if (plugin.getConfigManager().isDebug()) {
                    e.printStackTrace();
                }
            }
        }, 1L);
    }
}
