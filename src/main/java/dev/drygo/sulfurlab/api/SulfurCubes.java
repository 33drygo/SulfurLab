package dev.drygo.sulfurlab.api;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.SulfurCube;

// Public API: convenience entry point and physics presets for SulfurCubeBuilder.
//
//   SulfurCube cube = SulfurCubes.bouncy().spawn(location);
//   SulfurCube quick = SulfurCubes.spawn(location);
public final class SulfurCubes {

    private SulfurCubes() {}

    // Fresh builder with default physics.
    public static SulfurCubeBuilder builder() {
        return SulfurCubeBuilder.create();
    }

    // Spawns a default Sulfur Cube.
    public static SulfurCube spawn(Location location) {
        return builder().spawn(location);
    }

    // Spawns a default Sulfur Cube showing the given block.
    public static SulfurCube spawn(Location location, Material block) {
        return builder().block(block).spawn(location);
    }

    // --- presets (return a builder you can still tweak, then spawn) ---------

    // Very springy, keeps bouncing (1.0 is the max bounciness Minecraft allows).
    public static SulfurCubeBuilder bouncy() {
        return builder().bounciness(1.0).friction(1.0).airDrag(0.2);
    }

    // Slides far, almost no friction.
    public static SulfurCubeBuilder slippery() {
        return builder().friction(0.05).bounciness(0.5);
    }

    // Drifts down slowly, high air drag.
    public static SulfurCubeBuilder floaty() {
        return builder().airDrag(0.9).bounciness(0.5);
    }

    // Dead weight: no bounce, lots of friction.
    public static SulfurCubeBuilder heavy() {
        return builder().bounciness(0.0).friction(2.0).airDrag(0.1);
    }
}
