package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.api.mine.Flag;
import me.catalysmrl.catamines.gui.impl.BaseGui;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class MineListGui extends BaseGui {

    private final List<CataMine> mines;

    public MineListGui() {
        this.mines = CataMines.getInstance().getMineManager().getMines();
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&a&lCataMines List");
    }

    @Override
    public int getSize() {
        return 54;
    }

    @Override
    public void setItems() {
        // Fill empty slots with gray stained glass panes
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, glass);
        }

        // Close button in slot 49
        inventory.setItem(49, createItem(Material.BARRIER, "&c&lClose Menu", "&7Click to close this GUI."));

        // Add mines
        int slot = 0;
        for (CataMine mine : mines) {
            if (slot >= 45) {
                break;
            }

            boolean isStopped = Boolean.TRUE.equals(mine.getFlag(Flag.STOPPED));
            Material material = isStopped ? Material.REDSTONE_ORE : Material.DIAMOND_ORE;

            String status = isStopped ? "&c&lSTOPPED" : "&a&lRUNNING";

            inventory.setItem(slot++, createItem(
                    material,
                    "&b" + mine.getName(),
                    "&7Reset Mode: &e" + mine.getController().getResetMode(),
                    "&7Reset Delay: &e" + mine.getController().getResetDelay() + "s",
                    "&7Countdown: &e" + mine.getController().getCountdown() + "s",
                    "&7Status: " + status,
                    "",
                    "&eClick to configure this mine."
            ));
        }
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot == 49) {
            player.closeInventory();
            return;
        }

        if (slot >= 0 && slot < mines.size()) {
            CataMine mine = mines.get(slot);
            new MineEditorGui(mine).open(player);
        }
    }

    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            List<String> loreList = new ArrayList<>();
            for (String line : lore) {
                loreList.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(loreList);
            item.setItemMeta(meta);
        }
        return item;
    }
}
