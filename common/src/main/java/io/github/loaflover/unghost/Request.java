package io.github.loaflover.unghost;

import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/**
 * The only packet this mod adds, client to server. The server answers with ordinary vanilla packets,
 * so nothing has to be understood on the way back.
 */
public record Request(Kind kind, List<BlockPos> spots, int radius) {
    public enum Kind { BLOCKS, ITEMS, REFRESH }

    public static final int MAX_SPOTS = 32;

    public static Request blocks(List<BlockPos> spots) {
        return new Request(Kind.BLOCKS, spots, 0);
    }

    public static Request items() {
        return new Request(Kind.ITEMS, List.of(), 0);
    }

    public static Request refresh(int radius) {
        return new Request(Kind.REFRESH, List.of(), radius);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(kind.ordinal());
        switch (kind) {
            case BLOCKS -> {
                buf.writeByte(spots.size());
                spots.forEach(buf::writeBlockPos);
            }
            case REFRESH -> buf.writeByte(radius);
            case ITEMS -> {
            }
        }
    }

    public static Request read(FriendlyByteBuf buf) {
        int kind = buf.readUnsignedByte();
        switch (kind) {
            case 0 -> {
                int n = buf.readUnsignedByte();
                if (n > MAX_SPOTS) throw new DecoderException("Too many spots: " + n);
                List<BlockPos> spots = new ArrayList<>(n);
                for (int i = 0; i < n; i++) spots.add(buf.readBlockPos());
                return blocks(spots);
            }
            case 1 -> {
                return items();
            }
            case 2 -> {
                return refresh(buf.readUnsignedByte());
            }
            default -> throw new DecoderException("Unknown request: " + kind);
        }
    }
}
