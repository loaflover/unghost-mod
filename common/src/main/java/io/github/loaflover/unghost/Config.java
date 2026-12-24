package io.github.loaflover.unghost;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** One small commented properties file, read once at start-up. Missing or bad values fall back to the default. */
public final class Config {
    // Your own game
    public boolean blockCheck = true;
    public int blockCheckDelayTicks = 10;
    public boolean itemResync = true;
    public int itemResyncDelayTicks = 10;
    public boolean vanillaServerItemResync = false;
    public boolean refreshKey = true;
    public int refreshRadius = 4;
    public boolean stackHint = true;
    // When this copy runs the world or server
    public boolean serverBlocks = true;
    public boolean serverItems = true;
    public int serverMaxRadius = 6;

    public static Config load(Path file) {
        Properties p = new Properties();
        boolean existed = Files.exists(file);
        if (existed) {
            try (Reader in = Files.newBufferedReader(file)) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) {
                Unghost.LOG.warn("Could not read {}, using the defaults", file, e);
                return new Config();
            }
        }
        Config c = new Config();
        Entries e = new Entries(p);
        e.section("Your own game");
        c.blockCheck = e.bool("blockCheck", c.blockCheck,
                "Re-check blocks you break or place. Needs Unghost on the server too.");
        c.blockCheckDelayTicks = e.integer("blockCheckDelayTicks", c.blockCheckDelayTicks, 1, 100,
                "How long to wait before that check. 20 ticks = 1 second.");
        c.itemResync = e.bool("itemResync", c.itemResync,
                "Refresh the inventory after you click, drop, swap or craft.");
        c.itemResyncDelayTicks = e.integer("itemResyncDelayTicks", c.itemResyncDelayTicks, 5, 100,
                "How long your inventory must be left alone before that refresh.");
        c.vanillaServerItemResync = e.bool("vanillaServerItemResync", c.vanillaServerItemResync,
                "Do the same on servers without Unghost. This sends an extra click outside the window by itself, which an",
                "anti-cheat could mistake for a cheat, so only turn it on where you know that is fine.",
                "The refresh key works on those servers either way.");
        c.refreshKey = e.bool("refreshKey", c.refreshKey,
                "Turn the refresh key on or off. Choose the key itself in Options > Controls.");
        c.refreshRadius = e.integer("refreshRadius", c.refreshRadius, 1, 8,
                "How many blocks around you the refresh key covers.");
        c.stackHint = e.bool("stackHint", c.stackHint,
                "Say why a held stack will not merge with the same item under the mouse.");
        e.section("Only used when this copy runs the world or server");
        c.serverBlocks = e.bool("serverBlocks", c.serverBlocks,
                "Answer players who ask for the blocks near them.");
        c.serverItems = e.bool("serverItems", c.serverItems,
                "Answer players who ask for their own inventory.");
        c.serverMaxRadius = e.integer("serverMaxRadius", c.serverMaxRadius, 1, 8,
                "The largest refresh radius a player may ask for.");
        if (!existed || e.missing) {
            try {
                Files.createDirectories(file.getParent());
                Files.write(file, e.lines);
            } catch (IOException ex) {
                Unghost.LOG.warn("Could not write {}", file, ex);
            }
        }
        return c;
    }

    /** Reads values and collects the file text at the same time, so the two cannot drift apart. */
    private static final class Entries {
        final Properties p;
        final List<String> lines = new ArrayList<>(List.of("# Unghost settings. Restart the game after changing them."));
        boolean missing;

        Entries(Properties p) {
            this.p = p;
        }

        void section(String title) {
            lines.add("");
            lines.add("# ---- " + title + " ----");
        }

        boolean bool(String key, boolean def, String... comment) {
            String raw = raw(key);
            boolean v = "true".equalsIgnoreCase(raw) || !"false".equalsIgnoreCase(raw) && def;
            put(key, String.valueOf(v), comment);
            return v;
        }

        int integer(String key, int def, int min, int max, String comment) {
            int v = def;
            String raw = raw(key);
            if (raw != null) {
                try {
                    v = Math.max(min, Math.min(max, Integer.parseInt(raw)));
                } catch (NumberFormatException ex) {
                    Unghost.LOG.warn("{} should be a number, using {}", key, def);
                }
            }
            put(key, String.valueOf(v), comment + " (" + min + " to " + max + ")");
            return v;
        }

        private String raw(String key) {
            String raw = p.getProperty(key);
            missing |= raw == null;
            return raw == null ? null : raw.trim();
        }

        private void put(String key, String value, String... comment) {
            for (String line : comment) lines.add("# " + line);
            lines.add(key + "=" + value);
        }
    }
}
