package io.github.loaflover.unghost.platform;

import io.github.loaflover.unghost.Request;
import io.github.loaflover.unghost.ServerSide;
import io.github.loaflover.unghost.TestCommand;
import io.github.loaflover.unghost.Unghost;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(Unghost.ID)
public final class ForgeMain {
    /** Accepts every answer from the other side, including "not installed", so it can never refuse a connection. */
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Unghost.ID, Unghost.CHANNEL_PATH), () -> "1", v -> true, v -> true);

    public ForgeMain(FMLJavaModLoadingContext context) {
        Unghost.init(FMLPaths.CONFIGDIR.get());
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> TestCommand.register(e.getDispatcher()));
        CHANNEL.messageBuilder(Request.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(Request::write)
                .decoder(Request::read)
                .consumerMainThread((request, ctx) -> ServerSide.handle(ctx.get().getSender(), request))
                .add();
        if (FMLEnvironment.dist.isClient()) ForgeClient.init(context.getModEventBus());
    }
}
