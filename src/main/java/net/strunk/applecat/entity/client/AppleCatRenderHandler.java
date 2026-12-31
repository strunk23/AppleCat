package net.strunk.applecat.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.animal.feline.Cat;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.attachment.AppleCatAttachments;

public class AppleCatRenderHandler {

    private static AppleCatModel<Cat> appleCatModel;
    private static ModelPart catCollarBody;
    private static final ContextKey<Boolean> APPLE_CAT_ACTION_ACTIVE =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AppleCat.MOD_ID, "cat_action_active"));
    private static final Identifier APPLE_TEXTURE =
            Identifier.fromNamespaceAndPath(AppleCat.MOD_ID, "textures/entity/apple_cat.png");
    private static final Identifier CAT_COLLAR_TEXTURE =
            Identifier.withDefaultNamespace("textures/entity/cat/cat_collar.png");

    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(CatRenderer.class, (Cat cat, CatRenderState state) -> {
            if (cat.hasData(AppleCatAttachments.CAT_ACTION)
                    && cat.getData(AppleCatAttachments.CAT_ACTION).isActive()) {
                state.setRenderData(APPLE_CAT_ACTION_ACTIVE, true);
            }
        });
    }

    @SubscribeEvent
    public static void renderCat(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (!(event.getRenderState() instanceof CatRenderState state)) { return; }
        if (!Boolean.TRUE.equals(state.getRenderData(APPLE_CAT_ACTION_ACTIVE))) { return; }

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
        SubmitNodeCollector submitNodeCollector = event.getSubmitNodeCollector();
        int packedLight = state.lightCoords;
        int packedOverlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);

        poseStack.pushPose();
        try {
            poseStack.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
            poseStack.translate(0.0D, 1.2D, 0.0D);
            poseStack.scale(-0.8F, -0.8F, 0.8F);

            submitNodeCollector.submitCustomGeometry(
                    poseStack,
                    RenderTypes.entityCutout(state.texture),
                    (pose, vertexConsumer) -> appleCatModel.renderToBuffer(
                            poseStackFrom(pose), vertexConsumer, packedLight, packedOverlay, 0xFFFFFFFF
                    )
            );

            if (state.collarColor != null) {
                int collarColor = state.collarColor.getTextureDiffuseColor();
                submitNodeCollector.submitCustomGeometry(
                        poseStack,
                        RenderTypes.entityCutout(CAT_COLLAR_TEXTURE),
                        (pose, vertexConsumer) -> catCollarBody.render(
                                poseStackFrom(pose),
                                vertexConsumer,
                                packedLight,
                                packedOverlay,
                                collarColor
                        )
                );
            }

            submitNodeCollector.submitCustomGeometry(
                    poseStack,
                    RenderTypes.entityCutout(APPLE_TEXTURE),
                    (pose, vertexConsumer) -> appleCatModel.renderAppleToBuffer(
                            poseStackFrom(pose), vertexConsumer, packedLight, packedOverlay, 0xFFFFFFFF
                    )
            );
            event.setCanceled(true);
        } finally {
            poseStack.popPose();
        }
    }

    private static PoseStack poseStackFrom(PoseStack.Pose pose) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(pose.pose());
        return poseStack;
    }
}