package me.catalysmrl.catamines.gui.impl;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public abstract class BaseGui implements InventoryHolder {

    protected Inventory inventory;

    public abstract String getName();

    public abstract int getSize();

    public abstract void setItems();

    public abstract void onClick(InventoryClickEvent event);

    public void open(Player player) {
        this.inventory = Bukkit.createInventory(this, getSize(), getName());
        setItems();
        player.openInventory(this.inventory);
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
