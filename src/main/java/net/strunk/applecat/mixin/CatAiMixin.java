package net.strunk.applecat.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.feline.Cat;
import net.strunk.applecat.attachment.AppleCatAttachments;
import net.strunk.applecat.attachment.custom.CatActionAttachment;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class CatAiMixin {
    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void applecat$stopActiveCatAi(CallbackInfo ci) {
        if (!((Object) this instanceof Cat cat)) { return; }
        if (cat.level().isClientSide()) { return; }
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return; }

        CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);
        if (!action.isActive()) { return; }

        cat.stopInPlace();
        ci.cancel();
    }
}