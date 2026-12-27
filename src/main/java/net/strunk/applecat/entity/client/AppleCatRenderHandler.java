package net.strunk.applecat.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.Config;
import net.strunk.applecat.attachment.AppleCatAttachments;

import java.util.IdentityHashMap;
import java.util.Map;

public class AppleCatRenderHandler {

    private static AppleCatModel<Cat> appleCatModel;
    private static final Map<Cat, Boolean> originalInvisibility = new IdentityHashMap<>();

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
                LivingEntityRenderer.getOverlayCoords(cat, 0.0F),
                0xFFFFFFFF
        );

        VertexConsumer appleVertexConsumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(
                        ResourceLocation.fromNamespaceAndPath(AppleCat.MOD_ID, Config.TEXTURE_PATH.get())
                )
        );
        appleCatModel.renderAppleToBuffer(
                poseStack,
                appleVertexConsumer,
                event.getPackedLight(),
                LivingEntityRenderer.getOverlayCoords(cat, 0.0F),
                0xFFFFFFFF
        );

        poseStack.popPose();

        originalInvisibility.put(cat, cat.isInvisible());
        cat.setInvisible(true);
    }

    @SubscribeEvent
    public static void restoreCatVisibility(RenderLivingEvent.Post<? extends LivingEntity, ?> event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        Boolean wasInvisible = originalInvisibility.remove(cat);
        if (wasInvisible != null) {
            cat.setInvisible(wasInvisible);
        }
    }
}