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

public class CompositionEditorGui extends BaseGui {

    private final CataMine mine;
    private final CataMineRegion region;
    private final CataMineComposition composition;
    private final List<CataMineBlock> blocks;

    public CompositionEditorGui(CataMine mine, CataMineRegion region, CataMineComposition composition) {
        this.mine = mine;
        this.region = region;
        this.composition = composition;
        this.blocks = composition.getBlocks();
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&d&lBlocks: &b" + composition.getName());
    }

    @Override
    public int getSize() {
        return 54;
    }

    @Override
    public void setItems() {
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < getSize(); i++) {
            inventory.setItem(i, glass);
        }

        // Add blocks in slot 0 to 44
        int slot = 0;
        for (CataMineBlock block : blocks) {
            if (slot >= 45) {
                break;
            }

            String typeId = block.getBaseBlock().getBlockType().getId();
            String matName = typeId.replace("minecraft:", "").toUpperCase();
            Material material = Material.matchMaterial(matName);
            if (material == null) {
                material = Material.STONE;
            }

            inventory.setItem(slot++, createItem(
                    material,
                    "&b" + material.name(),
                    "&7Chance: &e" + block.getChance() + "%",
                    "",
                    "&eClick to adjust chance (+1/-1/+5/+10)",
                    "&6Shift-Click to remove block"
            ));
        }

        // Bottom row
        double sum = composition.getChanceSum();
        double remaining = 100.0 - sum;

        inventory.setItem(45, createItem(
                Material.BEACON,
                "&eChance Sum",
                "&7Total: &b" + String.format("%.2f", sum) + "%",
                "&7Remaining: &b" + String.format("%.2f", remaining) + "%"
        ));

        inventory.setItem(47, createItem(
                Material.CHEST,
                "&a&lQuick Add Blocks (Container)",
                "&7Click here to open a container.",
                "&7Put all block items you want to add",
                "&7to this composition in this container.",
                "&7They will be registered automatically on close."
        ));

        inventory.setItem(49, createItem(Material.BARRIER, "&cBack to Editor", "&7Click to return to mine editor."));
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
            new MineEditorGui(mine).open(player);
            return;
        }

        boolean save = false;

        if (slot == 47) {
            player.openInventory(new QuickBlockInputGui(mine, region, composition).getInventory());
        } else if (slot >= 0 && slot < blocks.size()) {
            CataMineBlock block = blocks.get(slot);
            if (event.isShiftClick()) {
                try {
                    composition.removeBlock(block);
                    save = true;
                    player.sendMessage(ChatColor.GREEN + "Removed block from composition.");
                } catch (IllegalArgumentException e) {
                    player.sendMessage(ChatColor.RED + e.getMessage());
                }
            } else {
                new BlockPercentageGui(mine, region, composition, block).open(player);
                return;
            }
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
