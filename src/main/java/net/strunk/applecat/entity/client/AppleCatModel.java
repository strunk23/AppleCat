package net.strunk.applecat.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;

public class AppleCatModel<T extends LivingEntity> extends EntityRenderState implements IAppleCatModel<T> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart backLegL;
    private final ModelPart backLegR;
    private final ModelPart frontLegL;
    private final ModelPart frontLegR;
    private final ModelPart apple;

    public AppleCatModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.backLegL = this.body.getChild("backLegL");
        this.backLegR = this.body.getChild("backLegR");
        this.frontLegL = this.body.getChild("frontLegL");
        this.frontLegR = this.body.getChild("frontLegR");
        this.apple = this.head.getChild("apple");
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        boolean appleVisible = apple.visible;
        apple.visible = false;
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        apple.visible = appleVisible;
    }

    @Override
    public void renderAppleToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        poseStack.pushPose();
        body.translateAndRotate(poseStack);
        head.translateAndRotate(poseStack);
        apple.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }

    @Override
    public void setupAnim(T t, float v, float v1, float v2, float v3, float v4) {

    }
}