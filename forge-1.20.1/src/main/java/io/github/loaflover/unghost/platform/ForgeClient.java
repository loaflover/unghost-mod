package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.client.ClientSide;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class ForgeClient {
    private ForgeClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(ClientSide.REFRESH_KEY));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) ClientSide.tick(Minecraft.getInstance());
        });
        ClientSide.init(new ClientSide.Link() {
            @Override
            public boolean serverHasMod() {
                var listener = Minecraft.getInstance().getConnection();
                return listener != null && ForgeMain.CHANNEL.isRemotePresent(listener.getConnection());
            }

            @Override
            public void send(Request request) {
                ForgeMain.CHANNEL.sendToServer(request);
            }
        });
    }
}
