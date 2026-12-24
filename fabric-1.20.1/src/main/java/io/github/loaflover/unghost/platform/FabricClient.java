package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.client.ClientSide;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(ClientSide.REFRESH_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(ClientSide::tick);
        ClientSide.init(new ClientSide.Link() {
            @Override
            public boolean serverHasMod() {
                return ClientPlayNetworking.canSend(FabricMain.CHANNEL);
            }

            @Override
            public void send(Request request) {
                FriendlyByteBuf buf = PacketByteBufs.create();
                request.write(buf);
                ClientPlayNetworking.send(FabricMain.CHANNEL, buf);
            }
        });
    }
}
