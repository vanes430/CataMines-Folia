package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.api.mine.Flag;
import me.catalysmrl.catamines.mine.components.region.CataMineRegion;
import me.catalysmrl.catamines.mine.components.composition.CataMineComposition;
import me.catalysmrl.catamines.gui.impl.BaseGui;
import me.catalysmrl.catamines.mine.components.manager.controller.CataMineController.ResetMode;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MineEditorGui extends BaseGui {

    private final CataMine mine;

    public MineEditorGui(CataMine mine) {
        this.mine = mine;
    }

    @Override
    public String getName() {
        return ChatColor.translateAlternateColorCodes('&', "&a&lEditor: &b" + mine.getName());
    }

    @Override
    public int getSize() {
        return 54;
    }

    @Override
    public void setItems() {
        // Fill base layout with black and gray glass panes (outer border black, inside gray)
        ItemStack blackGlass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        ItemStack grayGlass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < getSize(); i++) {
            boolean isBorder = i < 9 || i >= 45 || i % 9 == 0 || (i + 1) % 9 == 0;
            inventory.setItem(i, isBorder ? blackGlass : grayGlass);
        }

        boolean isStopped = Boolean.TRUE.equals(mine.getFlag(Flag.STOPPED));
        ResetMode mode = mine.getController().getResetMode();
        int delay = mine.getController().getResetDelay();
        double percentage = mine.getController().getResetPercentage();
        Double rewardChance = mine.getFlag(Flag.REWARD_CHANCE);
        if (rewardChance == null) {
            rewardChance = 10.0;
        }

        // Row 1 Settings
        inventory.setItem(10, createItem(
                isStopped ? Material.REDSTONE_BLOCK : Material.EMERALD_BLOCK,
                isStopped ? "&c&lStatus: STOPPED" : "&a&lStatus: RUNNING",
                "&8• &7Click to toggle the mine status.",
                "&8• &7If stopped, tasks and automatic",
                "  &7resets will be paused."
        ));

        Material modeMat = Material.CLOCK;
        if (mode == ResetMode.PERCENTAGE) modeMat = Material.STONE_PICKAXE;
        else if (mode == ResetMode.TIME_PERCENTAGE) modeMat = Material.COMPARATOR;

        inventory.setItem(12, createItem(
                modeMat,
                "&e&lReset Mode",
                "&8• &7Current Mode: &b" + mode,
                "",
                "&eClick to cycle mode."
        ));

        // Display Delay and Percentage dynamically based on Mode
        if (mode == ResetMode.TIME || mode == ResetMode.TIME_PERCENTAGE) {
            inventory.setItem(14, createItem(
                    Material.CLOCK,
                    "&e&lReset Delay",
                    "&8• &7Current Delay: &b" + delay + "s",
                    "",
                    "&aLeft-Click to add 10s",
                    "&cRight-Click to subtract 10s"
            ));
        } else {
            inventory.setItem(14, grayGlass);
        }

        if (mode == ResetMode.PERCENTAGE || mode == ResetMode.TIME_PERCENTAGE) {
            inventory.setItem(16, createItem(
                    Material.STONE_PICKAXE,
                    "&e&lReset Percentage",
                    "&8• &7Current Percentage: &b" + percentage + "%",
                    "",
                    "&aLeft-Click to add 5%",
                    "&cRight-Click to subtract 5%"
            ));
        } else {
            inventory.setItem(16, grayGlass);
        }

        // Row 2 Actions (Centered in slots 21, 22, 23)
        Location tpLoc = mine.getFlag(Flag.TELEPORT_LOCATION);
        inventory.setItem(21, createItem(
                Material.ENDER_PEARL, 
                "&e&lMine Teleport Location", 
                "&7Status: " + (tpLoc != null ? "&aSet" : "&cNot Set"),
                "",
                "&aLeft-Click: &7Teleport to Mine",
                "&cRight-Click: &7Set to current location"
        ));

        Location resetLoc = mine.getFlag(Flag.RESET_TELEPORT_LOCATION);
        inventory.setItem(22, createItem(
                Material.REDSTONE_TORCH, 
                "&e&lReset Teleport Location", 
                "&7Status: " + (resetLoc != null ? "&aSet" : "&cNot Set"),
                "",
                "&aLeft-Click: &7Teleport to Reset Location",
                "&cRight-Click: &7Set to current location"
        ));

        inventory.setItem(23, createItem(
                Material.FLINT_AND_STEEL, 
                "&c&lForce Reset Mine", 
                "&8• &7Click to manually queue reset."
        ));

        // Row 3 Submenus (Symmetric in slots 30 and 32)
        inventory.setItem(30, createItem(
                Material.COMPARATOR, 
                "&e&lConfigure Flags", 
                "&8• &7Click to configure warnings,", 
                "  &7distances, sounds, and alerts."
        ));
        inventory.setItem(32, createItem(
                Material.ANVIL, 
                "&e&lConfigure Blocks & Odds", 
                "&8• &7Click to manage mine block list,", 
                "  &7modify percentages, or delete blocks."
        ));

        // Row 4 Composition Configuration (Centered in slots 39, 40, 41)
        inventory.setItem(39, createItem(
                Material.CHEST,
                "&a&lInput Blocks (Container)",
                "&8• &7Click here to open a container.",
                "&8• &7Put all block items you want to add",
                "  &7to the mine's block composition.",
                "&8• &7They will be registered automatically on close."
        ));

        inventory.setItem(40, createItem(
                Material.EXPERIENCE_BOTTLE,
                "&a&lBlock Chance Settings",
                "&8• &7Default Block Chance: &b" + rewardChance + "%",
                "",
                "&aLeft-Click: &a+5%",
                "&cRight-Click: &c-5%",
                "",
                "&7This percentage determines the chance for",
                "&7new blocks added through the container."
        ));

        inventory.setItem(41, createItem(
                Material.LAVA_BUCKET,
                "&c&lClear Composition Blocks",
                "&8• &7Click to delete all blocks",
                "  &7configured in the default composition."
        ));

        // Bottom Center: Back to List
        inventory.setItem(49, createItem(
                Material.BARRIER, 
                "&c&lBack to List", 
                "&8• &7Click to return to mine list."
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

        if (slot == 49) {
            new MineListGui().open(player);
            return;
        }

        boolean save = false;

        switch (slot) {
            case 10:
                boolean isStopped = Boolean.TRUE.equals(mine.getFlag(Flag.STOPPED));
                mine.setFlag(Flag.STOPPED, !isStopped);
                save = true;
                break;
            case 12:
                ResetMode mode = mine.getController().getResetMode();
                ResetMode nextMode = ResetMode.TIME;
                if (mode == ResetMode.TIME) nextMode = ResetMode.PERCENTAGE;
                else if (mode == ResetMode.PERCENTAGE) nextMode = ResetMode.TIME_PERCENTAGE;
                mine.getController().setResetMode(nextMode);
                save = true;
                break;
            case 14:
                ResetMode modeCheck1 = mine.getController().getResetMode();
                if (modeCheck1 == ResetMode.TIME || modeCheck1 == ResetMode.TIME_PERCENTAGE) {
                    int delay = mine.getController().getResetDelay();
                    if (event.isLeftClick()) {
                        delay = Math.min(100000, delay + 10);
                    } else if (event.isRightClick()) {
                        delay = Math.max(1, delay - 10);
                    }
                    mine.getController().setResetDelay(delay);
                    save = true;
                }
                break;
            case 16:
                ResetMode modeCheck2 = mine.getController().getResetMode();
                if (modeCheck2 == ResetMode.PERCENTAGE || modeCheck2 == ResetMode.TIME_PERCENTAGE) {
                    double percentage = mine.getController().getResetPercentage();
                    if (event.isLeftClick()) {
                        percentage = Math.min(100.0, percentage + 5.0);
                    } else if (event.isRightClick()) {
                        percentage = Math.max(0.0, percentage - 5.0);
                    }
                    mine.getController().setResetPercentage(percentage);
                    save = true;
                }
                break;
            case 21:
                if (event.isLeftClick()) {
                    Location tpLoc = mine.getFlag(Flag.TELEPORT_LOCATION);
                    if (tpLoc != null) {
                        player.teleport(tpLoc);
                        player.sendMessage(ChatColor.GREEN + "Teleported to mine " + mine.getName());
                        player.closeInventory();
                    } else {
                        player.sendMessage(ChatColor.RED + "Teleport location not set for this mine!");
                    }
                } else if (event.isRightClick()) {
                    mine.setFlag(Flag.TELEPORT_LOCATION, player.getLocation());
                    player.sendMessage(ChatColor.GREEN + "Teleport location updated to your current location!");
                    save = true;
                }
                break;
            case 22:
                if (event.isLeftClick()) {
                    Location resetLoc = mine.getFlag(Flag.RESET_TELEPORT_LOCATION);
                    if (resetLoc != null) {
                        player.teleport(resetLoc);
                        player.sendMessage(ChatColor.GREEN + "Teleported to reset location of " + mine.getName());
                        player.closeInventory();
                    } else {
                        player.sendMessage(ChatColor.RED + "Reset teleport location not set for this mine!");
                    }
                } else if (event.isRightClick()) {
                    mine.setFlag(Flag.RESET_TELEPORT_LOCATION, player.getLocation());
                    player.sendMessage(ChatColor.GREEN + "Reset teleport location updated to your current location!");
                    save = true;
                }
                break;
            case 23:
                mine.reset(CataMines.getInstance());
                player.sendMessage(ChatColor.GREEN + "Resetting mine " + mine.getName());
                player.closeInventory();
                break;
            case 30:
                new MineFlagsGui(mine).open(player);
                break;
            case 32:
                List<CataMineRegion> targetRegionsAnvil = mine.getRegionManager().getChoices();
                if (!targetRegionsAnvil.isEmpty()) {
                    CataMineRegion targetRegion = targetRegionsAnvil.get(0);
                    List<CataMineComposition> targetComps = targetRegion.getCompositionManager().getChoices();
                    if (!targetComps.isEmpty()) {
                        new CompositionEditorGui(mine, targetRegion, targetComps.get(0)).open(player);
                    } else {
                        player.sendMessage(ChatColor.RED + "This mine has no compositions configured!");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "This mine has no regions configured!");
                }
                break;
            case 39:
                List<CataMineRegion> targetRegions = mine.getRegionManager().getChoices();
                if (!targetRegions.isEmpty()) {
                    CataMineRegion targetRegion = targetRegions.get(0);
                    List<CataMineComposition> targetComps = targetRegion.getCompositionManager().getChoices();
                    if (!targetComps.isEmpty()) {
                        player.openInventory(new QuickBlockInputGui(mine, targetRegion, targetComps.get(0)).getInventory());
                    } else {
                        player.sendMessage(ChatColor.RED + "This mine has no compositions configured!");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "This mine has no regions configured!");
                }
                break;
            case 40:
                Double chanceVal = mine.getFlag(Flag.REWARD_CHANCE);
                if (chanceVal == null) chanceVal = 10.0;
                if (event.isLeftClick()) {
                    chanceVal = Math.min(100.0, chanceVal + 5.0);
                } else if (event.isRightClick()) {
                    chanceVal = Math.max(0.0, chanceVal - 5.0);
                }
                mine.setFlag(Flag.REWARD_CHANCE, chanceVal);
                save = true;
                break;
            case 41:
                List<CataMineRegion> clearRegions = mine.getRegionManager().getChoices();
                if (!clearRegions.isEmpty()) {
                    CataMineRegion clearRegion = clearRegions.get(0);
                    List<CataMineComposition> clearComps = clearRegion.getCompositionManager().getChoices();
                    if (!clearComps.isEmpty()) {
                        clearComps.get(0).clearBlocks();
                        player.sendMessage(ChatColor.YELLOW + "Cleared all blocks for the default composition.");
                        save = true;
                    } else {
                        player.sendMessage(ChatColor.RED + "This mine has no compositions configured!");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "This mine has no regions configured!");
                }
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
