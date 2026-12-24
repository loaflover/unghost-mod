package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.ServerSide;
import io.github.loaflover.unghost.TestCommand;
import io.github.loaflover.unghost.Unghost;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Unghost.ID)
public final class NeoMain {
    record Payload(Request request) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Unghost.ID, Unghost.CHANNEL_PATH));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC =
                StreamCodec.of((buf, p) -> p.request.write(buf), buf -> new Payload(Request.read(buf)));

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    public NeoMain(IEventBus modBus) {
        Unghost.init(FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> TestCommand.register(e.getDispatcher()));
        // "optional" keeps this mod from ever refusing a connection to or from a side that lacks it.
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").optional()
                .playToServer(Payload.TYPE, Payload.CODEC, (payload, ctx) -> {
                    if (ctx.player() instanceof ServerPlayer player) ServerSide.handle(player, payload.request());
                }));
        if (FMLEnvironment.dist.isClient()) NeoClient.init(modBus);
    }
}
