package net.strunk.applecat.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.strunk.applecat.attachment.AppleCatAttachments;

public class AppleCatRenderHandler {

    private static AppleCatModel<Cat> appleCatModel;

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
        event.setCanceled(true);

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();

        poseStack.pushPose();

        poseStack.translate(0.0D, 1.5D, 0.0D);
        poseStack.scale(1.0F, -1.0F, 1.0F);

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
                OverlayTexture.NO_OVERLAY,
                0xFFFFFFFF
        );

        poseStack.popPose();
    }
}