package net.strunk.applecat.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.attachment.AppleCatAttachments;

public class AppleCatRenderHandler {

    private static AppleCatModel<Cat> appleCatModel;
    private static ModelPart catCollarBody;
    private static final ResourceLocation APPLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AppleCat.MOD_ID, "textures/entity/apple_cat.png");
    private static final ResourceLocation CAT_COLLAR_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/cat/cat_collar.png");

    @SubscribeEvent
    public static void renderCat(RenderLivingEvent.Pre<? extends LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();

        if (!(entity instanceof Cat cat)) { return; }
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return; }
        if (!cat.getData(AppleCatAttachments.CAT_ACTION).isActive()) { return; }

        if (appleCatModel == null) {
            ModelPart root = Minecraft.getInstance()
                    .getEntityModels()
                    .bakeLayer(AppleCatModel.LAYER_LOCATION);

            appleCatModel = new AppleCatModel<>(root);
        }

        if (catCollarBody == null) {
            ModelPart collarRoot = Minecraft.getInstance()
                    .getEntityModels()
                    .bakeLayer(ModelLayers.CAT_COLLAR);
            catCollarBody = collarRoot.getChild("body");
            catCollarBody.setPos(0.0F, 16.0F, -10.0F);
        }

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();

        poseStack.pushPose();

        float bodyYaw = Mth.rotLerp(event.getPartialTick(), cat.yBodyRotO, cat.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.translate(0.0D, 1.2D, 0.0D);
        poseStack.scale(-0.8F, -0.8F, 0.8F);

        appleCatModel.setupAnim(
                cat,
                0.0F,
                0.0F,
                cat.tickCount + event.getPartialTick(),
                0.0F,
                0.0F
        );

        VertexConsumer vertexConsumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(
                        cat.getVariant().value().texture()
                )
        );

        appleCatModel.renderToBuffer(
                poseStack,
                vertexConsumer,
                event.getPackedLight(),
                LivingEntityRenderer.getOverlayCoords(cat, 0.0F),
                0xFFFFFFFF
        );

        if (cat.isTame()) {
            VertexConsumer collarVertexConsumer = buffer.getBuffer(
                    RenderType.entityCutoutNoCull(CAT_COLLAR_TEXTURE)
            );
            catCollarBody.render(
                    poseStack,
                    collarVertexConsumer,
                    event.getPackedLight(),
                    LivingEntityRenderer.getOverlayCoords(cat, 0.0F),
                    cat.getCollarColor().getTextureDiffuseColor()
            );
        }

        VertexConsumer appleVertexConsumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(APPLE_TEXTURE)
        );
        appleCatModel.renderAppleToBuffer(
                poseStack,
                appleVertexConsumer,
                event.getPackedLight(),
                LivingEntityRenderer.getOverlayCoords(cat, 0.0F),
                0xFFFFFFFF
        );

        poseStack.popPose();
    }
}