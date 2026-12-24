package io.github.loaflover.unghost.mixin;

import io.github.loaflover.unghost.client.ClientSide;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One look at outgoing packets covers breaking, placing, clicking, dropping, swapping and crafting. */
@Mixin(Connection.class)
abstract class ConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
    private void unghost$look(Packet<?> packet, CallbackInfo ci) {
        ClientSide.onSend(packet);
    }
}
