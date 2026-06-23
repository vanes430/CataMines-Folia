package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.mine.components.composition.CataMineBlock;
import me.catalysmrl.catamines.mine.components.composition.CataMineComposition;
import me.catalysmrl.catamines.mine.components.region.CataMineRegion;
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

public class BlockPercentageGui extends BaseGui {

    private final CataMine mine;
    private final CataMineRegion region;
    private final CataMineComposition composition;
    private final CataMineBlock block;
    private final Material blockMaterial;

    public BlockPercentageGui(CataMine mine, CataMineRegion region, CataMineComposition composition, CataMineBlock block) {
        this.mine = mine;
        this.region = region;
        this.composition = composition;
        this.block = block;

        String typeId = block.getBaseBlock().getBlockType().getId();
        String matName = typeId.replace("minecraft:", "").toUpperCase();
        Material mat = Material.matchMaterial(matName);
        this.blockMaterial = mat != null ? mat : Material.STONE;
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&d&lAdjust Chance: &b" + blockMaterial.name());
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public void setItems() {
        // Fill borders with black stained glass panes
        ItemStack blackPane = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < getSize(); i++) {
            inventory.setItem(i, blackPane);
        }

        // Back button (slot 4)
        inventory.setItem(4, createItem(
                Material.BARRIER,
                "&c&lBack to Blocks",
                "&7Return to blocks configuration."
        ));

        // Decrements
        inventory.setItem(9, createItem(Material.RED_WOOL, "&c&l-10%", "&7Click to subtract 10.0%"));
        inventory.setItem(10, createItem(Material.RED_TERRACOTTA, "&c&l-5%", "&7Click to subtract 5.0%"));
        inventory.setItem(11, createItem(Material.RED_CONCRETE_POWDER, "&c&l-2%", "&7Click to subtract 2.0%"));
        inventory.setItem(12, createItem(Material.RED_STAINED_GLASS, "&c&l-1%", "&7Click to subtract 1.0%"));

        // Current Block Info
        inventory.setItem(13, createItem(
                blockMaterial,
                "&b&l" + blockMaterial.name(),
                "&7Current Chance: &e" + block.getChance() + "%",
                "",
                "&7Use the buttons around this item",
                "&7to adjust the spawning chance."
        ));

        // Increments
        inventory.setItem(14, createItem(Material.LIME_STAINED_GLASS, "&a&l+1%", "&7Click to add 1.0%"));
        inventory.setItem(15, createItem(Material.LIME_CONCRETE_POWDER, "&a&l+2%", "&7Click to add 2.0%"));
        inventory.setItem(16, createItem(Material.LIME_TERRACOTTA, "&a&l+5%", "&7Click to add 5.0%"));
        inventory.setItem(17, createItem(Material.EMERALD_BLOCK, "&a&l+10%", "&7Click to add 10.0%"));

        // Delete block button (slot 22)
        inventory.setItem(22, createItem(
                Material.TNT,
                "&c&lDelete Block",
                "&7Remove this block from the composition."
        ));
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot == 4) {
            new CompositionEditorGui(mine, region, composition).open(player);
            return;
        }

        if (slot == 22) {
            composition.removeBlock(block);
            player.sendMessage(ChatColor.RED + "Removed " + blockMaterial.name() + " from composition.");
            try {
                CataMines.getInstance().getMineManager().saveMine(mine);
            } catch (IOException e) {
                e.printStackTrace();
            }
            new CompositionEditorGui(mine, region, composition).open(player);
            return;
        }

        double adjust = 0.0;
        switch (slot) {
            case 9: adjust = -10.0; break;
            case 10: adjust = -5.0; break;
            case 11: adjust = -2.0; break;
            case 12: adjust = -1.0; break;
            case 14: adjust = 1.0; break;
            case 15: adjust = 2.0; break;
            case 16: adjust = 5.0; break;
            case 17: adjust = 10.0; break;
            default: return; // ignore clicks elsewhere
        }

        double newChance = block.getChance() + adjust;
        newChance = Math.max(0.0, Math.min(100.0, Math.round(newChance * 100.0) / 100.0)); // cap at 0% - 100%

        block.setChance(newChance);
        composition.setBlocks(composition.getBlocks());
        try {
            CataMines.getInstance().getMineManager().saveMine(mine);
        } catch (IOException e) {
            e.printStackTrace();
        }
        setItems(); // refresh items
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
