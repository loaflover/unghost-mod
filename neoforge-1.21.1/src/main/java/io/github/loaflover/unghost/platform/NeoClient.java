package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.client.ClientSide;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

final class NeoClient {
    private NeoClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(ClientSide.REFRESH_KEY));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ClientSide.tick(Minecraft.getInstance()));
        ClientSide.init(new ClientSide.Link() {
            @Override
            public boolean serverHasMod() {
                var listener = Minecraft.getInstance().getConnection();
                return listener != null && listener.hasChannel(NeoMain.Payload.TYPE);
            }

            @Override
            public void send(Request request) {
                PacketDistributor.sendToServer(new NeoMain.Payload(request));
            }
        });
    }
}
