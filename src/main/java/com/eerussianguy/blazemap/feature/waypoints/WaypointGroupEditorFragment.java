package com.eerussianguy.blazemap.feature.waypoints;

import org.lwjgl.glfw.GLFW;

import com.eerussianguy.blazemap.feature.waypoints.service.LocalState;
import com.eerussianguy.blazemap.feature.waypoints.service.WaypointGroup;
import com.eerussianguy.blazemap.lib.Helpers;
import com.eerussianguy.blazemap.lib.InheritedBoolean;
import com.eerussianguy.blazemap.lib.ObjHolder;
import com.eerussianguy.blazemap.lib.gui.components.SectionLabel;
import com.eerussianguy.blazemap.lib.gui.components.TextButton;
import com.eerussianguy.blazemap.lib.gui.components.TitleLabel;
import com.eerussianguy.blazemap.lib.gui.components.VanillaComponents;
import com.eerussianguy.blazemap.lib.gui.core.VolatileContainer;
import com.eerussianguy.blazemap.lib.gui.fragment.BaseFragment;
import com.eerussianguy.blazemap.lib.gui.fragment.FragmentContainer;

import net.minecraft.network.chat.TranslatableComponent;

public class WaypointGroupEditorFragment extends BaseFragment {
    private final WaypointGroup group;

    public WaypointGroupEditorFragment(WaypointGroup group) {
        super(Helpers.translate("blazemap.gui.waypoint_group_editor.title"), true, false);
        this.group = group;
    }

    @Override
    public void compose(FragmentContainer container, VolatileContainer volatiles) {
        container.setBaseWidth(160);

        if(container.titleConsumer.isPresent()) {
            container.titleConsumer.get().accept(getTitle());
        } else {
            container.addRow(new TitleLabel(getTitle()));
        }

        // BASIC INFORMATION ===========================================================================================
        ObjHolder<String> name = new ObjHolder<>(group.getNameString());
        container.addRow(VanillaComponents.makeTextField(font, 160, name)).fill();


        // VISIBILITY ===========================================================================================
        container.addRow(new SectionLabel("Visibility")).fill();

        // Default button text upon dialog opening
        TranslatableComponent mapVisText = Helpers.translate("blazemap.gui.button.map_visibility_fmt", group.getState().getMapVisibility());
        TranslatableComponent worldVisText = Helpers.translate("blazemap.gui.button.world_visibility_fmt", group.getState().getInWorldVisibility());

        TextButton mapVis = new TextButton(mapVisText, button -> {
            int direction = switch(button) {
                case GLFW.GLFW_MOUSE_BUTTON_1 -> 1;
                case GLFW.GLFW_MOUSE_BUTTON_2 -> -1;
                default -> 0;
            };

            if (direction == 0) return false;

            LocalState state = group.getState();
            state.setMapVisibility(Helpers.cycle(state.getMapVisibility(), direction));
            return true;
        });

        TextButton worldVis = new TextButton(worldVisText, button -> {
            int direction = switch(button) {
                case GLFW.GLFW_MOUSE_BUTTON_1 -> 1;
                case GLFW.GLFW_MOUSE_BUTTON_2 -> -1;
                default -> 0;
            };

            if (direction == 0) return false;

            LocalState state = group.getState();
            state.setInWorldVisibility(Helpers.cycle(state.getInWorldVisibility(), direction));
            return true;
        });

        // Update button text after clicking to represent new state
        mapVis.addPostClickFunc(button -> {
            InheritedBoolean state = this.group.getState().getMapVisibility();
            mapVis.updateText(Helpers.translate("blazemap.gui.button.map_visibility_fmt", state));
        });

        worldVis.addPostClickFunc(button -> {
            InheritedBoolean state = this.group.getState().getInWorldVisibility();
            worldVis.updateText(Helpers.translate("blazemap.gui.button.world_visibility_fmt", state));
        });

        container.addRow(mapVis, worldVis).fill();


        // SUBMIT ======================================================================================================
        TextButton submit = new TextButton(Helpers.translate("blazemap.gui.button.save"), button -> {
            group.setUserGivenName(name.get());
            container.dismiss();
        });
        container.addRow(submit.setSize(80, 20)).shouldCenter();


        container.finalise();
    }
}
