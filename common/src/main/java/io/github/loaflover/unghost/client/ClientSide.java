package io.github.loaflover.unghost.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.loaflover.unghost.Config;
import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.Unghost;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Watches what the game sends, and a moment later asks for the truth about the same blocks and items.
 * Everything here runs on the client thread.
 */
public final class ClientSide {
    /** How the loader talks to a server that also has the mod. */
    public interface Link {
        boolean serverHasMod();

        void send(Request request);
    }

    public static final String KEY_CATEGORY = "key.categories.unghost";
    public static final KeyMapping REFRESH_KEY = new KeyMapping("key.unghost.refresh",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, KEY_CATEGORY);

    private static final int REFRESH_COOLDOWN = 25;
    /** At least this long between two automatic inventory refreshes. */
    private static final int ITEM_GAP = 12;
    private static final int ITEM_GAP_VANILLA = 40;
    private static final int MAX_WAITING_SPOTS = 96;

    private static Link link;
    private static LocalPlayer lastPlayer;
    private static int ticks;
    private static final Map<BlockPos, Integer> spots = new LinkedHashMap<>();
    private static boolean itemsWaiting;
    private static int itemsDue;
    private static int itemsAllowedFrom;
    private static int refreshAllowedFrom;
    private static boolean ownClick;

    private ClientSide() {
    }

    public static void init(Link l) {
        link = l;
    }

    /** Called for every packet about to leave the client; only looks, never changes anything. */
    public static void onSend(Packet<?> packet) {
        if (link == null || ownClick) return;
        boolean relevant = packet instanceof ServerboundPlayerActionPacket || packet instanceof ServerboundUseItemOnPacket
                || packet instanceof ServerboundContainerClickPacket || packet instanceof ServerboundPlaceRecipePacket;
        if (!relevant || !Minecraft.getInstance().isSameThread()) return;

        if (packet instanceof ServerboundPlayerActionPacket action) {
            switch (action.getAction()) {
                case STOP_DESTROY_BLOCK -> spotTouched(action.getPos());
                case START_DESTROY_BLOCK -> {
                    // Blocks that break at once never send a "stop"; for the others the "stop" will follow.
                    var gameMode = Minecraft.getInstance().gameMode;
                    if (gameMode != null && !gameMode.isDestroying()) spotTouched(action.getPos());
                }
                case DROP_ITEM, DROP_ALL_ITEMS, SWAP_ITEM_WITH_OFFHAND -> itemsTouched();
                default -> {
                }
            }
        } else if (packet instanceof ServerboundUseItemOnPacket use) {
            BlockPos clicked = use.getHitResult().getBlockPos();
            spotTouched(clicked);
            spotTouched(clicked.relative(use.getHitResult().getDirection()));
        } else {
            itemsTouched();
        }
    }

    private static void spotTouched(BlockPos pos) {
        if (Unghost.config.blockCheck && spots.size() < MAX_WAITING_SPOTS) {
            spots.put(pos.immutable(), ticks + Unghost.config.blockCheckDelayTicks);
        }
    }

    private static void itemsTouched() {
        if (Unghost.config.itemResync) {
            itemsWaiting = true;
            itemsDue = ticks + Unghost.config.itemResyncDelayTicks;
        }
    }

    public static void tick(Minecraft mc) {
        ticks++;
        LocalPlayer player = mc.player;
        if (player != lastPlayer) {
            lastPlayer = player;
            spots.clear();
            itemsWaiting = false;
        }
        while (REFRESH_KEY.consumeClick()) refreshPressed();
        if (player == null || mc.getConnection() == null || player.isSpectator()) return;

        boolean modded = link.serverHasMod();
        if (!spots.isEmpty()) {
            if (modded) sendDueSpots();
            else spots.clear();
        }
        if (itemsWaiting && ticks - itemsDue >= 0 && ticks - itemsAllowedFrom >= 0) {
            if (modded) {
                if (handsOff(mc)) {
                    itemsWaiting = false;
                    itemsAllowedFrom = ticks + ITEM_GAP;
                    link.send(Request.items());
                }
            } else if (!Unghost.config.vanillaServerItemResync) {
                itemsWaiting = false;
            } else if (handsOff(mc) && vanillaResync(mc, player)) {
                itemsWaiting = false;
                itemsAllowedFrom = ticks + ITEM_GAP_VANILLA;
            }
        }
    }

    private static void sendDueSpots() {
        List<BlockPos> due = new ArrayList<>();
        Iterator<Map.Entry<BlockPos, Integer>> it = spots.entrySet().iterator();
        while (it.hasNext() && due.size() < Request.MAX_SPOTS) {
            Map.Entry<BlockPos, Integer> e = it.next();
            if (ticks - e.getValue() >= 0) {
                due.add(e.getKey());
                it.remove();
            }
        }
        if (!due.isEmpty()) link.send(Request.blocks(due));
    }

    /**
     * No refresh while a mouse button is held (a drag may be under way), nor in the creative inventory, where the
     * cursor exists only on this side and a refresh would empty it.
     */
    private static boolean handsOff(Minecraft mc) {
        if (mc.screen == null) return true;
        return !(mc.screen instanceof CreativeModeInventoryScreen)
                && !mc.mouseHandler.isLeftPressed() && !mc.mouseHandler.isRightPressed() && !mc.mouseHandler.isMiddlePressed();
    }

    /**
     * For servers without the mod: on the refresh key, or by itself only if the player turned that on. Sends the click the game sends when you click outside the window with nothing on
     * the cursor. It moves no items, but it carries the previous inventory revision, as a click does when it crosses
     * an update on the wire, and the server answers that with a full copy of the inventory.
     * Returns false if a player could not have made this click right now.
     */
    private static boolean vanillaResync(Minecraft mc, LocalPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!menu.getCarried().isEmpty()) return false;
        if (mc.screen == null && !standingStill(player)) return false;
        ownClick = true;
        try {
            player.connection.send(new ServerboundContainerClickPacket(menu.containerId, menu.getStateId() - 1 & 32767,
                    AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, 0, ClickType.THROW, ItemStack.EMPTY, new Int2ObjectOpenHashMap<>()));
        } finally {
            ownClick = false;
        }
        return true;
    }

    private static boolean standingStill(LocalPlayer p) {
        return p.onGround() && p.getDeltaMovement().horizontalDistanceSqr() < 1e-6 && !p.isUsingItem() && !p.swinging
                && !p.input.up && !p.input.down && !p.input.left && !p.input.right && !p.input.jumping && !p.input.shiftKeyDown;
    }

    /** Also reached from container screens, where key mappings do not count clicks. */
    public static void refreshPressed() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Config config = Unghost.config;
        if (link == null || player == null || !config.refreshKey || player.isSpectator()) return;
        String message;
        if (ticks - refreshAllowedFrom < 0) {
            message = "wait";
        } else if (mc.screen instanceof CreativeModeInventoryScreen) {
            message = "creative";
        } else if (!handsOff(mc)) {
            message = "busy";
        } else if (link.serverHasMod()) {
            link.send(Request.refresh(config.refreshRadius));
            message = "all";
        } else {
            message = vanillaResync(mc, player) ? "items_only" : "busy";
        }
        if (message.equals("all") || message.equals("items_only")) {
            refreshAllowedFrom = ticks + REFRESH_COOLDOWN;
            itemsWaiting = false;
        }
        player.displayClientMessage(Component.translatable("message.unghost." + message), true);
    }
}
