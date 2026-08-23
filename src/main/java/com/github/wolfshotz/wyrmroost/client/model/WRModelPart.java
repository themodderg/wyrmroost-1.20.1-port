package com.github.wolfshotz.wyrmroost.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Does not extend vanilla ModelPart - holds its own transform state and reimplements
// translateAndRotate() instead of inheriting it.
public class WRModelPart {
    // Mirrors vanilla ModelPart's own field defaults.
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public float xScale = 1;
    public float yScale = 1;
    public float zScale = 1;
    public boolean visible = true;
    public boolean skipDraw;

    public float defaultRotationX;
    public float defaultRotationY;
    public float defaultRotationZ;
    public float defaultPositionX;
    public float defaultPositionY;
    public float defaultPositionZ;
    public float defaultScaleX = 1;
    public float defaultScaleY = 1;
    public float defaultScaleZ = 1;
    public final int textureOffsetX;
    public final int textureOffsetY;
    public final WREntityModel<?> model;
    public boolean mirror;

    private final List<ModelPart.Cube> mutableCubes;
    private final Map<String, WRModelPart> mutableChildren;

    public WRModelPart(WREntityModel<?> model, int textureOffsetX, int textureOffsetY)
    {
        this(model, textureOffsetX, textureOffsetY, new ArrayList<>(), new HashMap<>());
    }

    private WRModelPart(WREntityModel<?> model, int textureOffsetX, int textureOffsetY, List<ModelPart.Cube> cubes, Map<String, WRModelPart> children)
    {
        this.mutableCubes = cubes;
        this.mutableChildren = children;
        this.textureOffsetX = textureOffsetX;
        this.textureOffsetY = textureOffsetY;
        model.boxList.add(this);
        this.model = model;
    }

    public void addBox(float offX, float offY, float offZ, float width, float height, float depth, float scaleFactor) {
        addBox(offX, offY, offZ, width, height, depth, scaleFactor, scaleFactor, scaleFactor);
    }

    public void addBox(float x, float y, float z, float sizeX, float sizeY, float sizeZ, float scaleX, float scaleY, float scaleZ) {
        ModelPart.Cube cube = new ModelPart.Cube(textureOffsetX, textureOffsetY, x, y, z, sizeX, sizeY, sizeZ, scaleX, scaleY, scaleZ, mirror, model.textureWidth, model.textureHeight, EnumSet.allOf(Direction.class));
        mutableCubes.add(cube);
    }

    public void setDefaultPose()
    {
        defaultRotationX = xRot;
        defaultRotationY = yRot;
        defaultRotationZ = zRot;
        defaultPositionX = x;
        defaultPositionY = y;
        defaultPositionZ = z;
        defaultScaleX = xScale;
        defaultScaleY = yScale;
        defaultScaleZ = zScale;
    }

    public void resetToDefaultPose()
    {
        xRot = defaultRotationX;
        yRot = defaultRotationY;
        zRot = defaultRotationZ;
        x = defaultPositionX;
        y = defaultPositionY;
        z = defaultPositionZ;
        xScale = defaultScaleX;
        yScale = defaultScaleY;
        zScale = defaultScaleZ;
    }

    public void walk(float speed, float degree, boolean invert, float offset, float weight, float limbSwing, float limbSwingAmount)
    {
        float rotation = Mth.cos(limbSwing * speed + offset) * degree * limbSwingAmount + weight * limbSwingAmount;
        xRot += invert? -rotation : rotation;
    }

    public void swing(float speed, float degree, boolean invert, float offset, float weight, float limbSwing, float limbSwingAmount)
    {
        float rotation = Mth.cos(limbSwing * speed + offset) * degree * limbSwingAmount + weight * limbSwingAmount;
        yRot += invert? -rotation : rotation;
    }

    public void flap(float speed, float degree, boolean invert, float offset, float weight, float limbSwing, float limbSwingAmount)
    {
        float rotation = Mth.cos(limbSwing * speed + offset) * degree * limbSwingAmount + weight * limbSwingAmount;
        zRot += invert? -rotation : rotation;
    }

    public void bob(float speed, float degree, boolean bounce, float limbSwing, float limbSwingAmount)
    {
        y += bounce?
                -Math.abs(Mth.sin(limbSwing * speed) * limbSwingAmount * degree) :
                Mth.sin(limbSwing * speed) * limbSwingAmount * degree - limbSwingAmount * degree;
    }

    public void addChild(WRModelPart part) {
        mutableChildren.put("child" + System.nanoTime(), part);
    }

    // Matches vanilla ModelPart#translateAndRotate: translate, combined ZYX rotation, then scale.
    public void translateAndRotate(PoseStack poseStack)
    {
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        if (xRot != 0.0F || yRot != 0.0F || zRot != 0.0F)
            poseStack.mulPose(new Quaternionf().rotationZYX(zRot, yRot, xRot));
        if (xScale != 1.0F || yScale != 1.0F || zScale != 1.0F)
            poseStack.scale(xScale, yScale, zScale);
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)
    {
        if (!this.visible) return;
        poseStack.pushPose();
        this.translateAndRotate(poseStack);
        if (!this.skipDraw)
        {
            PoseStack.Pose pose = poseStack.last();
            for (ModelPart.Cube cube : mutableCubes)
                cube.compile(pose, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
        for (WRModelPart part : mutableChildren.values())
            part.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }

    public void setRotationPoint(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void scale(float x, float y, float z) {
        xScale = x;
        yScale = y;
        zScale = z;
    }
}
