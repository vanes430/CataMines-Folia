package me.catalysmrl.catamines.gui.generic;

import me.catalysmrl.catamines.api.mine.CataMine;
import me.catalysmrl.catamines.mine.components.composition.CataMineComposition;
import me.catalysmrl.catamines.mine.components.region.CataMineRegion;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class QuickBlockInputGui implements InventoryHolder {

    private final CataMine mine;
    private final CataMineRegion region;
    private final CataMineComposition composition;
    private final Inventory inventory;

    public QuickBlockInputGui(CataMine mine, CataMineRegion region, CataMineComposition composition) {
        this.mine = mine;
        this.region = region;
        this.composition = composition;
        Double chanceVal = mine.getFlag(me.catalysmrl.catamines.api.mine.Flag.REWARD_CHANCE);
        if (chanceVal == null) {
            chanceVal = 10.0;
        }
        this.inventory = Bukkit.createInventory(this, 54, "Place Blocks Here (" + chanceVal + "% Chance)");
    }

    public CataMine getMine() {
        return mine;
    }

    public CataMineRegion getRegion() {
        return region;
    }

    public CataMineComposition getComposition() {
        return composition;
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
