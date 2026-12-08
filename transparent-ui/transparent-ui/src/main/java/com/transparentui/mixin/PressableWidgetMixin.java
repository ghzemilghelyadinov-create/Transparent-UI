package com.transparentui.mixin;

import com.transparentui.TransparentUi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void transparentui$render(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!TransparentUi.activeNow()) return;

        ClickableWidget w = (ClickableWidget) (Object) this;
        int x = w.getX(), y = w.getY(), wd = w.getWidth(), ht = w.getHeight();
        boolean hot = w.isSelected();

        int outline = hot ? 0xFFFFFFFF : 0xFF000000;
        int light = w.active ? 0xFFA0A0A0 : 0xFF606060;
        int dark = 0xFF3A3A3A;

        // внутренние блики/тени как у ванильной кнопки (только если не подсвечена)
        if (!hot) {
            ctx.fill(x + 1, y + 1, x + wd - 1, y + 2, light);          // верх
            ctx.fill(x + 1, y + 1, x + 2, y + ht - 1, light);          // лево
            ctx.fill(x + 1, y + ht - 3, x + wd - 1, y + ht - 1, dark); // низ
            ctx.fill(x + wd - 2, y + 1, x + wd - 1, y + ht - 1, dark); // право
        }
        // внешний контур
        ctx.fill(x, y, x + wd, y + 1, outline);
        ctx.fill(x, y + ht - 1, x + wd, y + ht, outline);
        ctx.fill(x, y, x + 1, y + ht, outline);
        ctx.fill(x + wd - 1, y, x + wd, y + ht, outline);

        int color = w.active ? 0xFFFFFFFF : 0xFFA0A0A0;
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, w.getMessage(), x + wd / 2, y + (ht - 8) / 2, color);
        ci.cancel();
    }
}
