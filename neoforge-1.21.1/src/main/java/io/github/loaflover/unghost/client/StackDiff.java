package io.github.loaflover.unghost.client;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** 1.21.1: items carry data components instead of one NBT tag. */
final class StackDiff {
    private StackDiff() {
    }

    static List<Component> reasons(ItemStack held, ItemStack other) {
        if (ItemStack.isSameItemSameComponents(held, other)) return List.of();
        List<Component> out = new ArrayList<>();
        DataComponentMap a = held.getComponents();
        DataComponentMap b = other.getComponents();
        Set<DataComponentType<?>> types = new LinkedHashSet<>(a.keySet());
        types.addAll(b.keySet());
        List<Component> unknown = new ArrayList<>();
        for (DataComponentType<?> type : types) {
            if (!Objects.equals(a.get(type), b.get(type))) add(type, a, b, out, unknown);
        }
        out.addAll(unknown); // the plain reasons first
        if (out.isEmpty()) out.add(Component.translatable("hint.unghost.hidden"));
        return out;
    }

    private static void add(DataComponentType<?> type, DataComponentMap a, DataComponentMap b, List<Component> out,
                            List<Component> unknown) {
        if (type == DataComponents.CUSTOM_NAME) {
            out.add(Component.translatable("hint.unghost.name"));
        } else if (type == DataComponents.LORE) {
            out.add(Component.translatable("hint.unghost.lore"));
        } else if (type == DataComponents.DAMAGE) {
            out.add(Component.translatable("hint.unghost.damage"));
        } else if (type == DataComponents.ENCHANTMENTS || type == DataComponents.STORED_ENCHANTMENTS) {
            out.add(Component.translatable("hint.unghost.enchantments"));
        } else if (type == DataComponents.REPAIR_COST) {
            out.add(Component.translatable("hint.unghost.repair_cost"));
        } else if (type == DataComponents.CUSTOM_DATA) {
            CompoundTag ca = a.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            CompoundTag cb = b.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (ca.isEmpty() && cb.isEmpty()) out.add(Component.translatable("hint.unghost.empty_tag"));
            else TagDiff.addDifferingKeys(ca, cb, unknown);
        } else {
            ResourceLocation id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            unknown.add(id == null ? Component.translatable("hint.unghost.hidden") : TagDiff.unknownKey(id.toString()));
        }
    }
}
