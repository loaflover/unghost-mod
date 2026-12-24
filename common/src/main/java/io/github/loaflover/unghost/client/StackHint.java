package io.github.loaflover.unghost.client;

import io.github.loaflover.unghost.Unghost;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The tooltip shown while a stack on the cursor hovers over the same item that it will not merge with. */
public final class StackHint {
    private static final int MAX_REASONS = 4;

    private StackHint() {
    }

    public static void render(GuiGraphics graphics, ItemStack held, Slot hovered, int x, int y) {
        if (!Unghost.config.stackHint || hovered == null) return;
        List<Component> lines = lines(held, hovered.getItem());
        if (!lines.isEmpty()) graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, x, y);
    }

    /** Empty when the stacks are different items, or would merge. */
    public static List<Component> lines(ItemStack held, ItemStack other) {
        if (held.isEmpty() || other.isEmpty() || !ItemStack.isSameItem(held, other)) return List.of();
        List<Component> reasons;
        if (held.getMaxStackSize() == 1 && other.getMaxStackSize() == 1) {
            reasons = List.of(Component.translatable("hint.unghost.single"));
        } else {
            reasons = StackDiff.reasons(held, other);
            if (reasons.isEmpty()) return List.of();
        }
        List<Component> lines = new ArrayList<>();
        lines.add(other.getHoverName());
        lines.add(Component.translatable("hint.unghost.title").withStyle(ChatFormatting.YELLOW));
        for (Component reason : reasons.subList(0, Math.min(MAX_REASONS, reasons.size()))) {
            lines.add(Component.literal(" - ").append(reason).withStyle(ChatFormatting.GRAY));
        }
        if (reasons.size() > MAX_REASONS) {
            lines.add(Component.literal(" - ").append(Component.translatable("hint.unghost.more", reasons.size() - MAX_REASONS))
                    .withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
