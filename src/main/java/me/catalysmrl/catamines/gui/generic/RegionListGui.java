package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.mine.components.region.CataMineRegion;
import me.catalysmrl.catamines.gui.impl.BaseGui;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class RegionListGui extends BaseGui {

    private final CataMine mine;
    private final List<CataMineRegion> regions;

    public RegionListGui(CataMine mine) {
        this.mine = mine;
        this.regions = mine.getRegionManager().getChoices();
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&d&lRegions: &b" + mine.getName());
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

        int slot = 10;
        for (CataMineRegion region : regions) {
            if (slot > 16) {
                break;
            }
            Material material = region.getType() == CataMineRegion.RegionType.SELECTION ? Material.GRASS_BLOCK : Material.PAPER;
            inventory.setItem(slot++, createItem(
                    material,
                    "&a" + region.getName(),
                    "&7Type: &e" + region.getType(),
                    "&7Volume: &e" + region.getVolume() + " blocks",
                    "",
                    "&eClick to configure compositions."
            ));
        }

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

        int regionIndex = slot - 10;
        if (regionIndex >= 0 && regionIndex < regions.size()) {
            CataMineRegion region = regions.get(regionIndex);
            new CompositionListGui(mine, region).open(player);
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
