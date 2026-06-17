package dev.drygo.sulfurlab.sulfur.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.drygo.sulfurlab.SulfurLab;
import dev.drygo.sulfurlab.api.SulfurCubeBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.SulfurCube;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public final class SulfurManager {
    public enum Property { BOUNCINESS, FRICTION, AIRDRAG }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, SulfurData>>() {}.getType();

    private static SulfurLab plugin;
    private static File file;
    private static final Map<String, SulfurData> sulfurs = new LinkedHashMap<>();
    private static List<String> blockKeys; // cached block ids for tab completion

    private SulfurManager() {}

    public static void init() {
        plugin = SulfurLab.getInstance();
        file = new File(plugin.getDataFolder(), "sulfurs.json");
        load();
    }

    public static void reload() {
        load();
    }

    // --- persistence -------------------------------------------------------

    public static void load() {
        sulfurs.clear();
        if (file == null) return;
        if (!file.exists()) {
            save();
            return;
        }
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Map<String, SulfurData> loaded = GSON.fromJson(r, MAP_TYPE);
            if (loaded != null) sulfurs.putAll(loaded);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load sulfurs.json: " + e.getMessage());
            return;
        }

        int alive = 0;
        for (Map.Entry<String, SulfurData> e : sulfurs.entrySet()) {
            SulfurCube cube = resolve(e.getValue());
            if (cube != null) {
                applyTo(cube, e.getValue());
                alive++;
            }
        }
        plugin.getLogger().info("Loaded " + sulfurs.size() + " sulfur(s) [" + alive + " alive, "
                + (sulfurs.size() - alive) + " not loaded].");
    }

    public static void save() {
        if (file == null) return;
        try {
            File dir = file.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            File tmp = new File(dir, file.getName() + ".tmp");
            try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
                GSON.toJson(sulfurs, MAP_TYPE, w);
            }
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to save sulfurs.json: " + e.getMessage());
        }
    }

    // --- registry ----------------------------------------------------------

    public static boolean exists(String name) {
        return sulfurs.containsKey(name);
    }

    public static Set<String> names() {
        return new TreeSet<>(sulfurs.keySet());
    }

    // Names plus the @all selector, for the kill completion.
    public static List<String> killTargets() {
        List<String> targets = new ArrayList<>(names());
        targets.add("@all");
        return targets;
    }

    // First free "sulfur_<n>" name, used when /new is run without a name.
    public static String generateName() {
        int i = 1;
        while (exists("sulfur_" + i)) i++;
        return "sulfur_" + i;
    }

    // All non-legacy block ids (paths like "stone"), cached, for tab completion.
    public static List<String> blockCompletions() {
        if (blockKeys == null) {
            List<String> keys = new ArrayList<>();
            for (Material m : Material.values()) {
                if (m.isBlock() && !m.isLegacy()) keys.add(m.getKey().getKey());
            }
            blockKeys = keys;
        }
        return blockKeys;
    }

    public static SulfurData getData(String name) {
        return sulfurs.get(name);
    }

    public static SulfurCube getEntity(String name) {
        return resolve(sulfurs.get(name));
    }

    public static SulfurCube create(String name, Location loc, SulfurData data) {
        SulfurCube cube = builderFor(data).spawn(loc);
        data.uuid = cube.getUniqueId();
        data.setLocation(loc);

        sulfurs.put(name, data);
        save();
        return cube;
    }

    public static boolean rename(String name, String newName) {
        SulfurData data = sulfurs.remove(name);
        if (data == null) return false;
        sulfurs.put(newName, data);
        save();
        return true;
    }

    public static boolean remove(String name, boolean killEntity) {
        SulfurData data = sulfurs.remove(name);
        if (data == null) return false;
        if (killEntity) {
            SulfurCube cube = resolve(data);
            if (cube != null) cube.remove();
        }
        save();
        return true;
    }

    public static int removeAll(boolean killEntity) {
        int n = sulfurs.size();
        if (killEntity) {
            for (SulfurData d : sulfurs.values()) {
                SulfurCube cube = resolve(d);
                if (cube != null) cube.remove();
            }
        }
        sulfurs.clear();
        save();
        return n;
    }

    // Drops any registry entry bound to the given entity. Used by the death listener.
    public static boolean removeByUuid(UUID uuid) {
        boolean removed = false;
        for (Iterator<Map.Entry<String, SulfurData>> it = sulfurs.entrySet().iterator(); it.hasNext(); ) {
            if (uuid.equals(it.next().getValue().uuid)) {
                it.remove();
                removed = true;
            }
        }
        if (removed) save();
        return removed;
    }

    // --- properties --------------------------------------------------------

    public static Property parseProperty(String s) {
        switch (s.toLowerCase(Locale.ROOT)) {
            case "bounciness": case "bounce": case "b": return Property.BOUNCINESS;
            case "friction":   case "f":                return Property.FRICTION;
            case "airdrag": case "air_drag": case "drag": case "a": return Property.AIRDRAG;
            default: return null;
        }
    }

    public static double defaultOf(Property p) {
        switch (p) {
            case BOUNCINESS: return SulfurData.DEFAULT_BOUNCINESS;
            case FRICTION:   return SulfurData.DEFAULT_FRICTION;
            case AIRDRAG:    return SulfurData.DEFAULT_AIR_DRAG;
            default:         return 0;
        }
    }

    // Minimum is 0 for all three (Minecraft clamps below this).
    public static double minOf(Property p) {
        return 0.0;
    }

    // Practical maxima. Bounciness is vanilla's real cap (1.0); friction and
    // air drag use saturation caps instead of vanilla's 2048 (beyond these the
    // effect no longer changes perceptibly).
    public static double maxOf(Property p) {
        switch (p) {
            case BOUNCINESS: return 1.0;
            case FRICTION:   return 10.0;
            case AIRDRAG:    return 100.0;
            default:         return 2048.0;
        }
    }

    public static boolean inRange(Property p, double value) {
        return value >= minOf(p) && value <= maxOf(p);
    }

    // Tab-completion hints for a property's value: default, min, max.
    public static List<String> valueSuggestions(Property p) {
        List<String> out = new ArrayList<>();
        for (double v : new double[]{ defaultOf(p), minOf(p), maxOf(p) }) {
            String s = format(v);
            if (!out.contains(s)) out.add(s);
        }
        return out;
    }

    // Trims a whole double to an int-looking string (1.0 -> "1").
    public static String format(double value) {
        if (value == Math.floor(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    public static void setProperty(String name, Property p, double value) {
        SulfurData d = sulfurs.get(name);
        if (d == null) return;
        switch (p) {
            case BOUNCINESS: d.bounciness = value; break;
            case FRICTION:   d.friction = value;   break;
            case AIRDRAG:    d.airDrag = value;    break;
        }
        SulfurCube cube = resolve(d);
        if (cube != null) applyTo(cube, d);
        save();
    }

    // Resets a property to its default and returns that default.
    public static double unsetProperty(String name, Property p) {
        double def = defaultOf(p);
        setProperty(name, p, def);
        return def;
    }

    // On a Sulfur Cube the sulfur_cube_content component is the BODY equipment
    // slot, so the displayed block is applied there as a block item.
    public static void setBlock(String name, String blockId) {
        SulfurData d = sulfurs.get(name);
        if (d == null) return;
        d.blockId = blockId;
        SulfurCube cube = resolve(d);
        if (cube != null) applyTo(cube, d);
        save();
    }

    // --- helpers -----------------------------------------------------------

    // Re-applies a cube's stored physics + block via the public builder API.
    public static void applyTo(SulfurCube cube, SulfurData data) {
        builderFor(data).apply(cube);
    }

    private static SulfurCubeBuilder builderFor(SulfurData data) {
        return SulfurCubeBuilder.create()
                .bounciness(data.bounciness)
                .friction(data.friction)
                .airDrag(data.airDrag)
                .block(data.blockId);
    }

    private static SulfurCube resolve(SulfurData data) {
        if (data == null || data.uuid == null) return null;
        Entity e = Bukkit.getEntity(data.uuid);
        return (e instanceof SulfurCube) ? (SulfurCube) e : null;
    }
}
