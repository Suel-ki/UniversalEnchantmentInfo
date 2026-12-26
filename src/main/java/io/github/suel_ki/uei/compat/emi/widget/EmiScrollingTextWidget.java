//? if emi {
package io.github.suel_ki.uei.compat.emi.widget;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import io.github.suel_ki.uei.client.scroll.EnchantmentScrollContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class EmiScrollingTextWidget extends Widget {
    private final Component text;
    private final Bounds bounds;
    private final boolean shadow;

    public EmiScrollingTextWidget(Component text, int x, int y, int maxX) {
        this(text, x, y, maxX, false);
    }

    public EmiScrollingTextWidget(Component text, int x, int y, int maxX, boolean shadow) {
        this.text = text;
        this.bounds = new Bounds(x, y, maxX - x, Minecraft.getInstance().font.lineHeight);
        this.shadow = shadow;
    }

    @Override
    public Bounds getBounds() {
        return bounds;
    }

    //? if <26 {
    /*@Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        render(g);
    }
    *///?} else {
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        render(g);
    }
    //?}

    private void render(GuiGraphicsExtractor g) {
        EnchantmentScrollContent.renderScrollingString(g, Minecraft.getInstance().font, text,
                bounds.x(), bounds.y(), bounds.x() + bounds.width(), bounds.y() + bounds.height(), -1, shadow);
    }
}
//?}
