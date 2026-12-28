package com.eerussianguy.blazemap.feature.waypoints.ui;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

import org.lwjgl.glfw.GLFW;

import com.eerussianguy.blazemap.BlazeMap;
import com.eerussianguy.blazemap.feature.waypoints.WaypointEditorFragment;
import com.eerussianguy.blazemap.feature.waypoints.WaypointGroupEditorFragment;
import com.eerussianguy.blazemap.feature.waypoints.service.LocalState;
import com.eerussianguy.blazemap.feature.waypoints.service.Waypoint;
import com.eerussianguy.blazemap.feature.waypoints.service.WaypointConfig;
import com.eerussianguy.blazemap.feature.waypoints.service.WaypointGroup;
import com.eerussianguy.blazemap.lib.Helpers;
import com.eerussianguy.blazemap.lib.InheritedBoolean;
import com.eerussianguy.blazemap.lib.gui.components.ImageButton;
import com.eerussianguy.blazemap.lib.gui.core.GuiConst;
import com.eerussianguy.blazemap.lib.gui.core.TooltipService;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;

public class WaypointManagerButton extends ImageButton {
    protected WaypointConfig waypoint;

    public WaypointManagerButton(WaypointConfig waypoint, ResourceLocation background, String tooltip, IntConsumer function) {
        this(waypoint, background, tooltip, button -> { function.accept(button); return true; });
    }
    public WaypointManagerButton(WaypointConfig waypoint, ResourceLocation background, String tooltip, IntPredicate function) {
        super(background, GuiConst.FONT_HEIGHT, GuiConst.FONT_HEIGHT, function);
        this.waypoint = waypoint;
        this.addTooltip(Helpers.translate(tooltip));
    }

    public static class Edit extends WaypointManagerButton {
        protected static final ResourceLocation EDIT = BlazeMap.resource("textures/gui/edit.png");

        public Edit(Waypoint waypoint) {
            super(waypoint, EDIT, "blazemap.gui.button.edit_waypoint",
                button -> { return new WaypointEditorFragment(waypoint).push(); });
        }

        public Edit(WaypointGroup group) {
            super(group, EDIT, "blazemap.gui.button.edit_group",
                button -> { return new WaypointGroupEditorFragment(group).push(); });
        }
    }

    public static class Delete extends WaypointManagerButton {
        protected static final ResourceLocation REMOVE = BlazeMap.resource("textures/gui/remove.png");
        protected static final TranslatableComponent tooltipNeedConfirm = Helpers.translate("blazemap.gui.tooltip.confirm_delete");
        protected static final TranslatableComponent tooltipDelete = Helpers.translate("blazemap.gui.button.delete");

        public Delete(WaypointTreeNode treeNode, WaypointConfig waypoint) {
            super(waypoint, REMOVE, "blazemap.gui.tooltip.confirm_delete", 
                button -> { // onClick
                    if (!Screen.hasShiftDown()) { return false; }

                    treeNode.delete();
                    treeNode.updater.run();
                    return true;
                }
            );
        }

        @Override
        protected void renderTooltip(PoseStack stack, int mouseX, int mouseY, TooltipService service) {
            TranslatableComponent tooltip;
            ChatFormatting style;

            if (!Screen.hasShiftDown()) {
                tooltip = tooltipNeedConfirm;
                style = ChatFormatting.YELLOW;
            } else {
                tooltip = tooltipDelete;
                style = ChatFormatting.RED;
            }

            service.drawTooltip(stack, mouseX, mouseY, tooltip.withStyle(style));
        }
    }

    public static class AddChild extends WaypointManagerButton {
        protected static final ResourceLocation ADD = BlazeMap.resource("textures/gui/add.png");

        public AddChild(WaypointTreeNode treeNode, WaypointGroup group) {
            super(group, ADD, "blazemap.gui.button.add_waypoint",
                button -> { return new WaypointEditorFragment(Helpers.getPlayer().blockPosition(), group).push(treeNode.updater); }
            );
        }
    }

    public static class MapVisibility extends WaypointManagerButton {
        protected static final ResourceLocation ON_OVERRIDE = BlazeMap.resource("textures/gui/on.png");
        protected static final ResourceLocation ON_INHERITED = BlazeMap.resource("textures/gui/on_inherited.png");
        protected static final ResourceLocation OFF_OVERRIDE = BlazeMap.resource("textures/gui/off.png");
        protected static final ResourceLocation OFF_INHERITED = BlazeMap.resource("textures/gui/off_inherited.png");

        public MapVisibility(WaypointConfig waypoint) {
            super(waypoint, ON_INHERITED, "blazemap.gui.button.map_visibility_show",
                button -> { // onClick
                    int direction = switch(button) {
                        case GLFW.GLFW_MOUSE_BUTTON_1 -> 1;
                        case GLFW.GLFW_MOUSE_BUTTON_2 -> -1;
                        default -> 0;
                    };

                    if (direction == 0) return false;

                    LocalState state = waypoint.getState();
                    state.setMapVisibility(Helpers.cycle(state.getMapVisibility(), direction));
                    return true;
                }
            );

            addPostClickFunc(button -> {
                // Update button state to match new LocalState
                setBgFromState();
                setTooltipFromState();
            });

            setBgFromState();
            setTooltipFromState();
        }

        private void setBgFromState() {
            LocalState state = this.waypoint.getState();

            switch (state.getMapVisibility()) {
                case TRUE -> background = MapVisibility.ON_OVERRIDE;
                case FALSE -> background = MapVisibility.OFF_OVERRIDE;
                case DEFAULT -> {
                    if (state.isMapVisible()) {
                        background = MapVisibility.ON_INHERITED;
                    } else {
                        background = MapVisibility.OFF_INHERITED;
                    };
                }
            };
        }

        private void setTooltipFromState() {
            LocalState state = this.waypoint.getState();

            switch (state.getMapVisibility()) {
                case TRUE -> replaceTooltip(Helpers.translate("blazemap.gui.button.map_visibility_show"));
                case FALSE -> replaceTooltip(Helpers.translate("blazemap.gui.button.map_visibility_hide"));
                case DEFAULT -> replaceTooltip(Helpers.translate("blazemap.gui.button.map_visibility_default"));
            }
        }

        // Overrides the getBackground function on ImageButton, which runs every frame.
        // Only in the case of the default visibility, which is the only instance in which the
        // background can change without the button being clicked (parent's state has changed),
        // should the background image be checked for update every frame.
        @Override
        protected ResourceLocation getBackground() {
            LocalState state = this.waypoint.getState();

            // If default state, will need to check which "default" icon to show in case parent has been toggled
            if (state.getMapVisibility() == InheritedBoolean.DEFAULT) {
                if (state.isMapVisible()) {
                    background = MapVisibility.ON_INHERITED;
                } else {
                    background = MapVisibility.OFF_INHERITED;
                };
            }

            return this.background;
        }
    }

    public static class WorldVisibility extends WaypointManagerButton {
        protected static final ResourceLocation ON_OVERRIDE = BlazeMap.resource("textures/gui/on.png");
        protected static final ResourceLocation ON_INHERITED = BlazeMap.resource("textures/gui/on_inherited.png");
        protected static final ResourceLocation OFF_OVERRIDE = BlazeMap.resource("textures/gui/off.png");
        protected static final ResourceLocation OFF_INHERITED = BlazeMap.resource("textures/gui/off_inherited.png");

        public WorldVisibility(WaypointConfig waypoint) {

            super(waypoint, ON_INHERITED, "blazemap.gui.button.world_visibility_show",
                button -> {
                    int direction = switch(button) {
                        case GLFW.GLFW_MOUSE_BUTTON_1 -> 1;
                        case GLFW.GLFW_MOUSE_BUTTON_2 -> -1;
                        default -> 0;
                    };

                    if (direction == 0) return false;

                    LocalState state = waypoint.getState();
                    state.setInWorldVisibility(Helpers.cycle(state.getInWorldVisibility(), direction));
                    return true;
                }
            );

            setBgFromState();
            setTooltipFromState();
        }

        @Override
        public boolean onClick(int button) {
            boolean result = super.onClick(button);

            // Update button state to match new LocalState
            setBgFromState();
            setTooltipFromState();

            return result;
        }

        private void setBgFromState() {
            LocalState state = this.waypoint.getState();

            switch (state.getInWorldVisibility()) {
                case TRUE -> background = MapVisibility.ON_OVERRIDE;
                case FALSE -> background = MapVisibility.OFF_OVERRIDE;
                case DEFAULT -> {
                    if (state.isInWorldVisible()) {
                        background = MapVisibility.ON_INHERITED;
                    } else {
                        background = MapVisibility.OFF_INHERITED;
                    };
                }
            };
        }

        private void setTooltipFromState() {
            LocalState state = this.waypoint.getState();

            switch (state.getInWorldVisibility()) {
                case TRUE -> replaceTooltip(Helpers.translate("blazemap.gui.button.world_visibility_show"));
                case FALSE -> replaceTooltip(Helpers.translate("blazemap.gui.button.world_visibility_hide"));
                case DEFAULT -> replaceTooltip(Helpers.translate("blazemap.gui.button.world_visibility_default"));
            }
        }

        // Overrides the getBackground function on ImageButton, which runs every frame.
        // Only in the case of the default visibility, which is the only instance in which the
        // background can change without the button being clicked (parent's state has changed),
        // should the background image be checked for update every frame.
        @Override
        protected ResourceLocation getBackground() {
            LocalState state = this.waypoint.getState();

            // If default state, will need to check which "default" icon to show in case parent has been toggled
            if (state.getInWorldVisibility() == InheritedBoolean.DEFAULT) {
                if (state.isInWorldVisible()) {
                    background = MapVisibility.ON_INHERITED;
                } else {
                    background = MapVisibility.OFF_INHERITED;
                };
            }

            return this.background;
        }
    }
}
