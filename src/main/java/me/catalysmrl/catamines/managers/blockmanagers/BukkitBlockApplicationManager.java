package me.catalysmrl.catamines.managers.blockmanagers;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.catalysmrl.catamines.mine.components.region.CataMineRegion;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class BukkitBlockApplicationManager extends BlockApplicator {

    private ScheduledTask bukkitTask;

    public BukkitBlockApplicationManager(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    public void start() {
        bukkitTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> this.handleQueue(), 1L, 1L);
    }

    @Override
    public void cancel() {
        if (bukkitTask != null) {
            bukkitTask.cancel();
        }
    }

    @Override
    protected void fillRegion(CataMineRegion region) {
        org.bukkit.World bukkitWorld = null;
        int chunkX = 0;
        int chunkZ = 0;

        if (region instanceof me.catalysmrl.catamines.mine.components.region.impl.SelectionRegion) {
            me.catalysmrl.catamines.mine.components.region.impl.SelectionRegion selReg =
                    (me.catalysmrl.catamines.mine.components.region.impl.SelectionRegion) region;
            if (selReg.getRegion() != null && selReg.getRegion().getWorld() != null) {
                bukkitWorld = com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(selReg.getRegion().getWorld());
                com.sk89q.worldedit.math.BlockVector3 minPoint = selReg.getRegion().getMinimumPoint();
                chunkX = minPoint.x() >> 4;
                chunkZ = minPoint.z() >> 4;
            }
        } else if (region instanceof me.catalysmrl.catamines.mine.components.region.impl.SchematicRegion) {
            me.catalysmrl.catamines.mine.components.region.impl.SchematicRegion schemReg =
                    (me.catalysmrl.catamines.mine.components.region.impl.SchematicRegion) region;
            if (schemReg.getWorld() != null && schemReg.getLocation() != null) {
                bukkitWorld = com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(schemReg.getWorld());
                com.sk89q.worldedit.math.BlockVector3 location = schemReg.getLocation();
                chunkX = location.x() >> 4;
                chunkZ = location.z() >> 4;
            }
        }

        if (bukkitWorld != null) {
            org.bukkit.Bukkit.getRegionScheduler().run(plugin, bukkitWorld, chunkX, chunkZ, task -> region.fill());
        } else {
            region.fill();
        }
    }
}
