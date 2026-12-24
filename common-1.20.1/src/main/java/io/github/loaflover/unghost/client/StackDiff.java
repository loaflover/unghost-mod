package io.github.loaflover.unghost.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 1.20.1: items carry an NBT tag. */
final class StackDiff {
    private StackDiff() {
    }

    static List<Component> reasons(ItemStack held, ItemStack other) {
        if (ItemStack.isSameItemSameTags(held, other)) return List.of();
        List<Component> out = new ArrayList<>();
        CompoundTag a = held.getTag();
        CompoundTag b = other.getTag();
        if ((a == null || a.isEmpty()) && (b == null || b.isEmpty())) {
            // Equal tags but still refused means the loader compared something we cannot see.
            out.add(Component.translatable((a == null) != (b == null) ? "hint.unghost.empty_tag" : "hint.unghost.hidden"));
            return out;
        }
        a = a == null ? new CompoundTag() : a;
        b = b == null ? new CompoundTag() : b;
        List<Component> unknown = new ArrayList<>();
        for (String key : TagDiff.differingKeys(a, b)) {
            Tag ta = a.get(key);
            Tag tb = b.get(key);
            switch (key) {
                case "display" -> display(ta, tb, out, unknown);
                case "Damage" -> out.add(Component.translatable("hint.unghost.damage"));
                case "Enchantments", "StoredEnchantments" -> out.add(Component.translatable("hint.unghost.enchantments"));
                case "RepairCost" -> out.add(Component.translatable("hint.unghost.repair_cost"));
                default -> unknown.add(TagDiff.unknownKey(TagDiff.path(key, ta, tb)));
            }
        }
        out.addAll(unknown); // the plain reasons first
        if (out.isEmpty()) out.add(Component.translatable("hint.unghost.hidden"));
        return out;
    }

    private static void display(Tag a, Tag b, List<Component> out, List<Component> unknown) {
        CompoundTag ca = a instanceof CompoundTag c ? c : new CompoundTag();
        CompoundTag cb = b instanceof CompoundTag c ? c : new CompoundTag();
        Set<String> keys = TagDiff.differingKeys(ca, cb);
        for (String key : keys) {
            switch (key) {
                case "Name" -> out.add(Component.translatable("hint.unghost.name"));
                case "Lore" -> out.add(Component.translatable("hint.unghost.lore"));
                default -> unknown.add(TagDiff.unknownKey("display > " + key));
            }
        }
        if (keys.isEmpty()) out.add(Component.translatable("hint.unghost.empty_tag"));
    }
}
