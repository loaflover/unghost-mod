package io.github.loaflover.unghost;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Real ghosts are rare and hard to cause, so this shows one player a block and an item that do not exist. */
public final class TestCommand {
    private TestCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("unghost").requires(s -> s.hasPermission(2))
                .then(Commands.literal("test").executes(c -> haunt(c.getSource()))));
    }

    /** Only the player's own view is changed. Nothing in the world or the inventory is touched. */
    private static int haunt(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        if (player.isCreative()) {
            // There the player's own game may create any item it shows, so the ghost would become real.
            source.sendFailure(Component.literal("Switch to survival mode first."));
            return 0;
        }
        int slot = 0;
        while (slot < Inventory.getSelectionSize() && !player.getInventory().getItem(slot).isEmpty()) slot++;
        if (!player.level().getBlockState(pos).isAir() || slot == Inventory.getSelectionSize()) {
            source.sendFailure(Component.literal("You need an empty hotbar slot and two free blocks in front of you."));
            return 0;
        }
        player.connection.send(new ClientboundBlockUpdatePacket(pos, Blocks.SPONGE.defaultBlockState()));
        player.connection.send(new ClientboundContainerSetSlotPacket(player.inventoryMenu.containerId,
                player.inventoryMenu.getStateId(), InventoryMenu.USE_ROW_SLOT_START + slot, new ItemStack(Items.DIAMOND)));
        source.sendSuccess(() -> Component.literal("You now see a sponge and a diamond that do not exist. Break or right-click "
                + "the sponge, and move any other item in your inventory: each ghost should be gone about half a second later. "
                + "The refresh key (F9) removes both at once."), false);
        return 1;
    }
}
