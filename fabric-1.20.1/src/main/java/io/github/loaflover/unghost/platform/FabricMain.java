package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.ServerSide;
import io.github.loaflover.unghost.TestCommand;
import io.github.loaflover.unghost.Unghost;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

public final class FabricMain implements ModInitializer {
    static final ResourceLocation CHANNEL = new ResourceLocation(Unghost.ID, Unghost.CHANNEL_PATH);

    @Override
    public void onInitialize() {
        Unghost.init(FabricLoader.getInstance().getConfigDir());
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> TestCommand.register(dispatcher));
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buf, sender) -> {
            Request request = Request.read(buf);
            server.execute(() -> ServerSide.handle(player, request));
        });
    }
}
