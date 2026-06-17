package dev.drygo.sulfurlab.api;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.SulfurCube;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

// Public API: fluent helper to spawn (or reconfigure) a Sulfur Cube with custom
// physics and block, without the Bukkit boilerplate. Independent from the
// plugin's registry/persistence — it only creates cubes.
//
//   SulfurCube cube = SulfurCubeBuilder.create()
//           .bounciness(2.0)
//           .block(Material.SLIME_BLOCK)
//           .spawn(location);
public final class SulfurCubeBuilder {
    private double bounciness = 1.0;
    private double friction = 1.0;
    private double airDrag = 0.2;
    private String blockId = "minecraft:sulfur";
    private Integer size;     // null = leave vanilla default
    private Boolean glowing;  // null = leave as-is

    private SulfurCubeBuilder() {}

    public static SulfurCubeBuilder create() {
        return new SulfurCubeBuilder();
    }

    public SulfurCubeBuilder bounciness(double value) {
        this.bounciness = value;
        return this;
    }

    public SulfurCubeBuilder friction(double value) {
        this.friction = value;
        return this;
    }

    public SulfurCubeBuilder airDrag(double value) {
        this.airDrag = value;
        return this;
    }

    // Block shown by the cube (its absorbed block). Null/blank clears it.
    public SulfurCubeBuilder block(String blockId) {
        this.blockId = blockId;
        return this;
    }

    public SulfurCubeBuilder block(Material material) {
        this.blockId = material == null ? null : material.getKey().toString();
        return this;
    }

    public SulfurCubeBuilder size(int size) {
        this.size = size;
        return this;
    }

    public SulfurCubeBuilder glowing(boolean glowing) {
        this.glowing = glowing;
        return this;
    }

    // Spawns a new cube at the location with this configuration.
    public SulfurCube spawn(Location location) {
        World world = location.getWorld();
        if (world == null) throw new IllegalArgumentException("Location has no world");
        SulfurCube cube = (SulfurCube) world.spawnEntity(location, EntityType.SULFUR_CUBE);
        apply(cube);
        return cube;
    }

    // Applies this configuration to an existing cube. Unset size/glowing are
    // left untouched.
    public void apply(SulfurCube cube) {
        setAttribute(cube, Attribute.BOUNCINESS, bounciness);
        setAttribute(cube, Attribute.FRICTION_MODIFIER, friction);
        setAttribute(cube, Attribute.AIR_DRAG_MODIFIER, airDrag);
        applyBlock(cube, blockId);
        if (size != null) cube.setSize(size);
        if (glowing != null) cube.setGlowing(glowing);
    }

    private static void setAttribute(SulfurCube cube, Attribute attribute, double value) {
        AttributeInstance instance = cube.getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    // On a Sulfur Cube the displayed block is the BODY equipment slot.
    private static void applyBlock(SulfurCube cube, String blockId) {
        EntityEquipment equipment = cube.getEquipment();
        if (equipment == null) return;
        ItemStack item = null;
        if (blockId != null && !blockId.isBlank()) {
            Material material = Material.matchMaterial(blockId);
            if (material != null && material.isItem()) item = new ItemStack(material);
        }
        equipment.setItem(EquipmentSlot.BODY, item);
    }
}
