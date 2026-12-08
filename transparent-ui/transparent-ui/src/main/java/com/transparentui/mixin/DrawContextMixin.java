package com.transparentui.mixin;

import com.transparentui.TextureSwapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
    // Без дескриптора: срабатывает на все перегрузки drawTexture с одним аргументом Identifier.
    @ModifyVariable(method = "drawTexture", at = @At("HEAD"), argsOnly = true)
    private Identifier transparentui$swap(Identifier id) {
        return TextureSwapper.swap(id);
    }
}
