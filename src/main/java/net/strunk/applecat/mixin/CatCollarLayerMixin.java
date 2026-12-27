package net.strunk.applecat.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.world.entity.animal.Cat;
import net.strunk.applecat.attachment.AppleCatAttachments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CatCollarLayer.class)
public abstract class CatCollarLayerMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void applecat$skipVanillaCollarForActiveCat(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Cat cat, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return; }
        if (!cat.getData(AppleCatAttachments.CAT_ACTION).isActive()) { return; }

        ci.cancel();
    }
}
