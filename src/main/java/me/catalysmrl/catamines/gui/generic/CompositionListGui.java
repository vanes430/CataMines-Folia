package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.mine.components.composition.CataMineComposition;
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

public class CompositionListGui extends BaseGui {

    private final CataMine mine;
    private final CataMineRegion region;
    private final List<CataMineComposition> compositions;

    public CompositionListGui(CataMine mine, CataMineRegion region) {
        this.mine = mine;
        this.region = region;
        this.compositions = region.getCompositionManager().getChoices();
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&d&lCompositions: &b" + region.getName());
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
        for (CataMineComposition composition : compositions) {
            if (slot > 16) {
                break;
            }
            inventory.setItem(slot++, createItem(
                    Material.WRITTEN_BOOK,
                    "&a" + composition.getName(),
                    "&7Chance: &e" + composition.getChance() + "%",
                    "&7Blocks: &e" + composition.getBlocks().size(),
                    "",
                    "&eClick to configure blocks."
            ));
        }

        inventory.setItem(22, createItem(Material.BARRIER, "&cBack to Regions", "&7Click to return to regions list."));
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
            new RegionListGui(mine).open(player);
            return;
        }

        int compIndex = slot - 10;
        if (compIndex >= 0 && compIndex < compositions.size()) {
            CataMineComposition composition = compositions.get(compIndex);
            new CompositionEditorGui(mine, region, composition).open(player);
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
