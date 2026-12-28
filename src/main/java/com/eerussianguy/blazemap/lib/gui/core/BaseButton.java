package com.eerussianguy.blazemap.lib.gui.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

import com.eerussianguy.blazemap.lib.gui.trait.ComponentSounds;
import com.mojang.blaze3d.vertex.PoseStack;

public abstract class BaseButton<T extends BaseButton<T>> extends BaseComponent<T> implements ComponentSounds, GuiEventListener {
    private final IntPredicate function;
    private IntConsumer postClick;
    protected final ArrayList<Component> tooltips = new ArrayList<>();

    public BaseButton(IntConsumer function) {
        this(button -> {
            // IntConsumer to IntPredicate (assume always return success)
            function.accept(button); return true;
        });
    }

    public BaseButton(IntPredicate function) {
        this.function = function;
    }

    protected boolean onClick(int button) {
        if (function.test(button)) {
            playOkSound();
        } else {
            playDeniedSound();
        }

        if (postClick != null) {
            postClick.accept(button);
        }

        return true;
    }

    /**
     * Used to add an additional function that will always run after the onClick function.
     * This function will always be run regardless of the outcome of the onClick function.
     *
     * This is designed primarily to allow for updates that change the button state,
     * which cannot be accessed from a function passed during said button's construction,
     * since the button doesn't yet exist to be accessed at that point.
     */
    public void addPostClickFunc(IntConsumer function) {
        this.postClick = function;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(!isEnabled()){
            playDeniedSound();
            return true;
        }
        return onClick(button);
    }

    public void addTooltip(Component ... components) {
        tooltips.addAll(Arrays.asList(components));
    }

    public void replaceTooltip(Component ... components) {
        tooltips.clear();
        tooltips.addAll(Arrays.asList(components));
    }

    @Override
    protected void renderTooltip(PoseStack stack, int mouseX, int mouseY, TooltipService service) {
        if(tooltips.size() == 0) return;
        service.drawTooltip(stack, mouseX, mouseY, tooltips);
    }
}
