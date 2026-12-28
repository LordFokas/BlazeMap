package com.eerussianguy.blazemap.lib.gui.components;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

import net.minecraft.resources.ResourceLocation;

import com.eerussianguy.blazemap.lib.Colors;
import com.eerussianguy.blazemap.lib.RenderHelper;
import com.eerussianguy.blazemap.lib.gui.core.BaseButton;
import com.mojang.blaze3d.vertex.PoseStack;

public class ImageButton extends BaseButton<ImageButton> {
    protected ResourceLocation background;

    public ImageButton(ResourceLocation background, int width, int height, IntConsumer function) {
        this(background, width, height, button -> { function.accept(button); return true; });
    }
    public ImageButton(ResourceLocation background, int width, int height, IntPredicate function) {
        super(function);
        this.background = background;
        this.setSize(width, height);
    }

    protected int getTint() {
        return Colors.NO_TINT;
    }

    @Override
    public void render(PoseStack stack, boolean hasMouse, int mouseX, int mouseY) {
        RenderHelper.drawTexturedQuad(getBackground(), getTint(), stack, 0, 0, getWidth(), getHeight());
    }

    // Gets the background to render. Can be overridden by child classes if need to check for changes each frame
    protected ResourceLocation getBackground() {
        return this.background;
    }
}
