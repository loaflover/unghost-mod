package io.github.loaflover.unghost;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Answers requests. Runs on the server thread only. */
public final class ServerSide {
    /** Further than any normal reach, but still right next to the player. */
    private static final double MAX_DISTANCE = 12;

    /** Keyed by connection: survives death, forgotten once the player leaves. */
    private static final Map<Object, Limits> LIMITS = new WeakHashMap<>();

    private static final class Limits {
        final long now = System.nanoTime();
        final Budget spots = new Budget(128, 40, now);
        final Budget items = new Budget(4, 2, now);
        final Budget refresh = new Budget(1, 1, now);
    }

    private ServerSide() {
    }

    public static void handle(ServerPlayer player, Request request) {
        if (player == null || player.hasDisconnected() || player.isRemoved()) return;
        Limits limits = LIMITS.computeIfAbsent(player.connection, k -> new Limits());
        long now = System.nanoTime();
        switch (request.kind()) {
            case BLOCKS -> {
                if (Unghost.config.serverBlocks && limits.spots.take(Math.max(1, request.spots().size()), now)) {
                    sendSpots(player, request.spots());
                }
            }
            case ITEMS -> {
                if (Unghost.config.serverItems && limits.items.take(1, now)) sendItems(player);
            }
            case REFRESH -> {
                if (!limits.refresh.take(1, now)) return;
                if (Unghost.config.serverItems) sendItems(player);
                if (Unghost.config.serverBlocks) {
                    sendCube(player, Math.max(1, Math.min(Unghost.config.serverMaxRadius, request.radius())));
                }
            }
        }
    }

    /** What the server itself does when it notices a click based on an outdated inventory. */
    private static void sendItems(ServerPlayer player) {
        player.containerMenu.broadcastFullState();
        // An open container does not include armour, off hand or the 2x2 grid, so send those as well.
        if (player.containerMenu != player.inventoryMenu) player.inventoryMenu.sendAllDataToRemote();
    }

    private static void sendSpots(ServerPlayer player, Iterable<BlockPos> spots) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Set<BlockPos> wanted = new LinkedHashSet<>();
        for (BlockPos spot : spots) {
            if (eye.distanceToSqr(Vec3.atCenterOf(spot)) > MAX_DISTANCE * MAX_DISTANCE) continue;
            wanted.add(spot);
            for (Direction d : Direction.values()) wanted.add(spot.relative(d));
        }
        for (BlockPos pos : wanted) {
            if (!visibleInPrinciple(level, pos)) continue;
            player.connection.send(new ClientboundBlockUpdatePacket(level, pos));
            sendBlockEntity(player, level, pos);
        }
    }

    private static void sendCube(ServerPlayer player, int radius) {
        ServerLevel level = player.serverLevel();
        BlockPos centre = player.blockPosition();
        Long2ObjectMap<ShortSet> sections = new Long2ObjectOpenHashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius), centre.offset(radius, radius, radius))) {
            if (visibleInPrinciple(level, pos)) {
                sections.computeIfAbsent(SectionPos.asLong(pos), k -> new ShortOpenHashSet())
                        .add(SectionPos.sectionRelativePos(pos));
            }
        }
        for (Long2ObjectMap.Entry<ShortSet> e : sections.long2ObjectEntrySet()) {
            SectionPos section = SectionPos.of(e.getLongKey());
            LevelChunk chunk = loadedChunk(level, section.x(), section.z());
            if (chunk == null) continue;
            player.connection.send(new ClientboundSectionBlocksUpdatePacket(section, e.getValue(),
                    chunk.getSection(chunk.getSectionIndexFromSectionY(section.y()))));
            for (short s : e.getValue()) sendBlockEntity(player, level, section.relativeToBlockPos(s));
        }
    }

    private static void sendBlockEntity(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).hasBlockEntity()) return;
        BlockEntity be = level.getBlockEntity(pos);
        Packet<?> update = be == null ? null : be.getUpdatePacket();
        if (update != null) player.connection.send(update);
    }

    /**
     * Only blocks with at least one side that is not covered by a solid block. A fully buried block could not be
     * seen anyway, and naming it would undo the work of mods that hide ores. Never loads a chunk.
     */
    private static boolean visibleInPrinciple(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || loadedChunk(level, pos.getX() >> 4, pos.getZ() >> 4) == null) return false;
        BlockPos.MutableBlockPos side = new BlockPos.MutableBlockPos();
        for (Direction d : Direction.values()) {
            side.setWithOffset(pos, d);
            if (level.isOutsideBuildHeight(side)) return true;
            LevelChunk chunk = loadedChunk(level, side.getX() >> 4, side.getZ() >> 4);
            if (chunk == null) continue;
            BlockState state = chunk.getBlockState(side);
            if (!state.isSolidRender(level, side)) return true;
        }
        return false;
    }

    private static LevelChunk loadedChunk(ServerLevel level, int x, int z) {
        return level.getChunkSource().getChunkNow(x, z);
    }
}
