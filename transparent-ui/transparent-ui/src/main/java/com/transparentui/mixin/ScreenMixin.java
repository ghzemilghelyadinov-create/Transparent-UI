package com.transparentui.mixin;

import com.transparentui.TransparentUi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow protected MinecraftClient client;

    // Убирает затемнение и размытие мира за экраном (пауза, инвентарь, прочие экраны в игре).
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void transparentui$noBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (client != null && client.world != null && TransparentUi.active((Screen) (Object) this)) {
            ci.cancel();
        }
    }
}
