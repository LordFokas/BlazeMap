package com.eerussianguy.blazemap.feature.waypoints.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.resources.ResourceLocation;

import com.eerussianguy.blazemap.feature.waypoints.WaypointGroupEditorFragment;
import com.eerussianguy.blazemap.feature.waypoints.service.Waypoint;
import com.eerussianguy.blazemap.feature.waypoints.service.WaypointGroup;
import com.eerussianguy.blazemap.lib.Colors;
import com.eerussianguy.blazemap.lib.gui.components.Tree;
import com.eerussianguy.blazemap.lib.gui.core.BaseComponent;
import com.eerussianguy.blazemap.lib.gui.core.TooltipService;
import com.mojang.blaze3d.vertex.PoseStack;

public class WaypointGroupNode extends WaypointTreeNode {
    private final WaypointGroup group;
    private final ArrayList<? extends Tree.TreeItem> children;
    private boolean open = true;

    public WaypointGroupNode(BaseComponent<?> parent, WaypointGroup group, Runnable delete) {
        super(parent, group, delete, "blazemap.gui.button.edit_group");
        this.group = group;
        this.children = new ArrayList<>(group.getAll().stream().map(this::makeChild).toList());

        addButtons(group);
    }

    private WaypointLeaf makeChild(Waypoint waypoint) {
        ResourceLocation id = waypoint.getID();
        return new WaypointLeaf(
            getParent(),
            waypoint,
            group,
            () -> {
                group.remove(id);
            }
        );
    }

    @Override
    public void render(PoseStack stack, boolean hasMouse, int mouseX, int mouseY) {
        renderFlatBackground(stack, 0xFF444444);

        stack.pushPose();
            stack.translate(getHeight(), getHeight() / 2F - 4, 0);
            this.getFont().draw(stack, open ? "v" : ">", -9, 1, Colors.BLACK);
        stack.popPose();

        super.render(stack, hasMouse, mouseX, mouseY);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Tree.TreeItem> getChildren() {
        if(open) {
            children.removeIf(Tree.TreeItem::wasDeleted);
            return (List<Tree.TreeItem>) children;
        }
        else {
            return Collections.EMPTY_LIST;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if(super.mouseClicked(mouseX, mouseY, button)) return true;

        this.open = !this.open;
        updater.run();

        if(open) playUpSound();
        else playDownSound();

        return true;
    }

    @Override
    protected boolean isDeletable() {
        return group.management.canDelete;
    }

    @Override
    protected boolean isEditable() {
        return group.management.canEdit;
    }

    @Override
    protected boolean editNode() {
        return new WaypointGroupEditorFragment(group).push();
    }

    @Override
    protected void renderTooltip(PoseStack stack, int mouseX, int mouseY, TooltipService service) {
        super.renderTooltip(stack, mouseX, mouseY, service);
    }
}
