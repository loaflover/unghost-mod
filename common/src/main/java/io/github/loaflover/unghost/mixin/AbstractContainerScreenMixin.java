package io.github.loaflover.unghost.mixin;

import io.github.loaflover.unghost.client.ClientSide;
import io.github.loaflover.unghost.client.StackHint;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin extends Screen {
    @Shadow
    @Final
    protected AbstractContainerMenu menu;
    @Shadow
    protected Slot hoveredSlot;

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "renderTooltip", at = @At("TAIL"))
    private void unghost$hint(GuiGraphics graphics, int x, int y, CallbackInfo ci) {
        StackHint.render(graphics, menu.getCarried(), hoveredSlot, x, y);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void unghost$refresh(int key, int scan, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        // Leave text fields (anvil, creative search) alone in case the key was changed to a letter.
        if (ClientSide.REFRESH_KEY.matches(key, scan) && !(getFocused() instanceof EditBox)) {
            ClientSide.refreshPressed();
            cir.setReturnValue(true);
        }
    }
}
