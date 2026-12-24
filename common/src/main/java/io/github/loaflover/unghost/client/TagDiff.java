package io.github.loaflover.unghost.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.Set;

/** Names the parts in which two NBT compounds differ. Used for item tags (1.20.1) and custom data (1.21.1). */
final class TagDiff {
    private TagDiff() {
    }

    static void addDifferingKeys(CompoundTag a, CompoundTag b, List<Component> out) {
        for (String key : differingKeys(a, b)) out.add(unknownKey(path(key, a.get(key), b.get(key))));
    }

    static Set<String> differingKeys(CompoundTag a, CompoundTag b) {
        Set<String> keys = new TreeSet<>(a.getAllKeys());
        keys.addAll(b.getAllKeys());
        keys.removeIf(k -> Objects.equals(a.get(k), b.get(k)));
        return keys;
    }

    /** Follows nested compounds for as long as only one entry differs, so the name says something useful. */
    static String path(String start, Tag a, Tag b) {
        StringBuilder path = new StringBuilder(start);
        for (int depth = 0; depth < 4 && a instanceof CompoundTag ca && b instanceof CompoundTag cb; depth++) {
            Set<String> keys = differingKeys(ca, cb);
            if (keys.size() != 1) break;
            String key = keys.iterator().next();
            path.append(" > ").append(key);
            a = ca.get(key);
            b = cb.get(key);
        }
        return path.toString();
    }

    /** "somemod:charge" names its mod; a bare "charge" does not, and then we say only what we know. */
    static Component unknownKey(String path) {
        int colon = path.indexOf(':');
        return colon > 0 && path.substring(0, colon).matches("[a-z0-9_.-]+")
                ? Component.translatable("hint.unghost.key_from", path, path.substring(0, colon))
                : Component.translatable("hint.unghost.key", path);
    }
}
