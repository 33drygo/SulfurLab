package dev.drygo.sulfurlab.sulfur.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

public class SulfurData {
    public static final double DEFAULT_BOUNCINESS = 1.0;
    public static final double DEFAULT_FRICTION = 1.0;
    public static final double DEFAULT_AIR_DRAG = 0.2;
    public static final String DEFAULT_BLOCK_ID = "minecraft:sulfur";

    public UUID uuid;
    public String world;
    public double x, y, z;

    public double bounciness = DEFAULT_BOUNCINESS;
    public double friction = DEFAULT_FRICTION;
    public double airDrag = DEFAULT_AIR_DRAG;
    public String blockId = DEFAULT_BLOCK_ID;

    public SulfurData() {}

    // Null when the stored world is not loaded.
    public Location getLocation() {
        World w = world == null ? null : Bukkit.getWorld(world);
        return w == null ? null : new Location(w, x, y, z);
    }

    public void setLocation(Location loc) {
        this.world = loc.getWorld() == null ? null : loc.getWorld().getName();
        this.x = loc.getX();
        this.y = loc.getY();
        this.z = loc.getZ();
    }
}
