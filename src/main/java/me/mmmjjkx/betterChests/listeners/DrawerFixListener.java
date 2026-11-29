package me.mmmjjkx.betterChests.listeners;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import me.mmmjjkx.betterChests.BetterChests;
import me.mmmjjkx.betterChests.items.chests.SimpleDrawer;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.world.EntitiesLoadEvent;

import java.util.Collection;

public class DrawerFixListener implements Listener {

    public DrawerFixListener() {
        // Chunks loaded before this plugin was enabled (spawn chunks) are not covered by EntitiesLoadEvent:
        // check them once, after Slimefun has loaded its block data
        Bukkit.getScheduler().runTaskLater(BetterChests.INSTANCE, () -> {
            for (World world : Bukkit.getWorlds()) {
                removeOrphans(world, world.getEntities());
            }
        }, 100L);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onOpenDrawer(InventoryOpenEvent e) {
        Inventory inv = e.getInventory();
        Location loc = inv.getLocation();
        if (loc != null) {
            SlimefunItem item = BlockStorage.check(loc);
            if (item instanceof SimpleDrawer) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onMove(InventoryMoveItemEvent e) {
        Location l = e.getDestination().getLocation();
        if (l != null) {
            SlimefunItem item = BlockStorage.check(l);
            if (item instanceof SimpleDrawer) {
                e.setCancelled(true);
            }
        }
    }

    /** Removes drawer displays (the barrier icon and texts) whose drawer is gone, e.g. from older versions. */
    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent e) {
        removeOrphans(e.getWorld(), e.getEntities());
    }

    private static void removeOrphans(World world, Collection<? extends Entity> loaded) {
        // Without Slimefun's block data for this world every drawer would look gone: do nothing then
        if (BlockStorage.getStorage(world) == null) {
            return;
        }
        for (Entity entity : loaded) {
            if (entity.isValid() && SimpleDrawer.isOrphanDisplay(entity)) {
                entity.remove();
            }
        }
    }
}
