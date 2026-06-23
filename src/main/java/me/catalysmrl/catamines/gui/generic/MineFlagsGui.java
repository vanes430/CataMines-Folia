package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.api.mine.Flag;
import me.catalysmrl.catamines.gui.impl.BaseGui;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MineFlagsGui extends BaseGui {

    private final CataMine mine;

    public MineFlagsGui(CataMine mine) {
        this.mine = mine;
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&e&lFlags: &b" + mine.getName());
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public void setItems() {
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < getSize(); i++) {
            inventory.setItem(i, glass);
        }

        boolean warn = Boolean.TRUE.equals(mine.getFlag(Flag.WARN));
        boolean hotbar = Boolean.TRUE.equals(mine.getFlag(Flag.WARN_HOTBAR));
        boolean global = Boolean.TRUE.equals(mine.getFlag(Flag.WARN_GLOBAL));
        Integer seconds = mine.getFlag(Flag.WARN_SECONDS);
        if (seconds == null) seconds = 5;
        Integer distance = mine.getFlag(Flag.WARN_DISTANCE);
        if (distance == null) distance = 10;
        boolean tp = Boolean.TRUE.equals(mine.getFlag(Flag.TELEPORT_PLAYERS));

        inventory.setItem(10, createItem(
                Material.PAPER,
                "&bToggle Warning",
                "&7Status: " + (warn ? "&aEnabled" : "&cDisabled"),
                "",
                "&eClick to toggle."
        ));

        inventory.setItem(11, createItem(
                Material.MAP,
                "&bToggle Warn Hotbar",
                "&7Status: " + (hotbar ? "&aEnabled" : "&cDisabled"),
                "",
                "&eClick to toggle."
        ));

        inventory.setItem(12, createItem(
                Material.COMPASS,
                "&bToggle Warn Global",
                "&7Status: " + (global ? "&aEnabled" : "&cDisabled"),
                "",
                "&eClick to toggle."
        ));

        inventory.setItem(13, createItem(
                Material.CLOCK,
                "&bWarn Seconds",
                "&7Seconds: &e" + seconds + "s",
                "",
                "&aLeft-Click to add 1s",
                "&cRight-Click to subtract 1s"
        ));

        inventory.setItem(14, createItem(
                Material.DIAMOND_BOOTS,
                "&bWarn Distance",
                "&7Distance: &e" + distance,
                "",
                "&aLeft-Click to add 1",
                "&cRight-Click to subtract 1"
        ));

        inventory.setItem(15, createItem(
                Material.ENDER_PEARL,
                "&bTeleport Players on Reset",
                "&7Status: " + (tp ? "&aEnabled" : "&cDisabled"),
                "",
                "&eClick to toggle."
        ));

        inventory.setItem(22, createItem(Material.BARRIER, "&cBack to Editor", "&7Click to return to mine editor."));
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot == 22) {
            new MineEditorGui(mine).open(player);
            return;
        }

        boolean save = false;

        switch (slot) {
            case 10:
                mine.setFlag(Flag.WARN, !Boolean.TRUE.equals(mine.getFlag(Flag.WARN)));
                save = true;
                break;
            case 11:
                mine.setFlag(Flag.WARN_HOTBAR, !Boolean.TRUE.equals(mine.getFlag(Flag.WARN_HOTBAR)));
                save = true;
                break;
            case 12:
                mine.setFlag(Flag.WARN_GLOBAL, !Boolean.TRUE.equals(mine.getFlag(Flag.WARN_GLOBAL)));
                save = true;
                break;
            case 13:
                Integer seconds = mine.getFlag(Flag.WARN_SECONDS);
                if (seconds == null) seconds = 5;
                if (event.isLeftClick()) seconds = Math.min(300, seconds + 1);
                else if (event.isRightClick()) seconds = Math.max(1, seconds - 1);
                mine.setFlag(Flag.WARN_SECONDS, seconds);
                save = true;
                break;
            case 14:
                Integer distance = mine.getFlag(Flag.WARN_DISTANCE);
                if (distance == null) distance = 10;
                if (event.isLeftClick()) distance = Math.min(1000, distance + 1);
                else if (event.isRightClick()) distance = Math.max(1, distance - 1);
                mine.setFlag(Flag.WARN_DISTANCE, distance);
                save = true;
                break;
            case 15:
                mine.setFlag(Flag.TELEPORT_PLAYERS, !Boolean.TRUE.equals(mine.getFlag(Flag.TELEPORT_PLAYERS)));
                save = true;
                break;
        }

        if (save) {
            try {
                CataMines.getInstance().getMineManager().saveMine(mine);
            } catch (IOException e) {
                e.printStackTrace();
            }
            setItems();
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
