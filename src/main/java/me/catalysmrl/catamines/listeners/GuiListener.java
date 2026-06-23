package me.catalysmrl.catamines.listeners;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.api.mine.Flag;
import me.catalysmrl.catamines.gui.generic.QuickBlockInputGui;
import me.catalysmrl.catamines.gui.impl.BaseGui;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class GuiListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() instanceof BaseGui) {
            BaseGui gui = (BaseGui) event.getInventory().getHolder();
            gui.onClick(event);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof QuickBlockInputGui) {
            QuickBlockInputGui holder = (QuickBlockInputGui) event.getInventory().getHolder();
            CataMine mine = holder.getMine();
            me.catalysmrl.catamines.mine.components.region.CataMineRegion region = holder.getRegion();
            me.catalysmrl.catamines.mine.components.composition.CataMineComposition composition = holder.getComposition();

            Player player = (Player) event.getPlayer();
            String targetPath = mine.getName() + ":" + region.getName() + ":" + composition.getName();

            Double chanceVal = mine.getFlag(Flag.REWARD_CHANCE);
            if (chanceVal == null) {
                chanceVal = 10.0;
            }

            int count = 0;
            java.util.Set<String> processedBlocks = new java.util.HashSet<>();
            for (ItemStack item : event.getInventory().getContents()) {
                if (item != null && item.getType() != Material.AIR && item.getType().isBlock()) {
                    String blockName = item.getType().name().toLowerCase();
                    if (processedBlocks.add(blockName)) {
                        String cmd = "catamines set " + targetPath + " " + blockName + " " + chanceVal + "%";
                        player.performCommand(cmd);
                        count++;
                    }
                }
            }

            if (count > 0) {
                Bukkit.getRegionScheduler().runDelayed(
                        CataMines.getInstance(),
                        player.getLocation(),
                        task -> new me.catalysmrl.catamines.gui.generic.CompositionEditorGui(mine, region, composition).open(player),
                        1L
                );
            }
        }
    }
}
