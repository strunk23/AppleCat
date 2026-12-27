package net.strunk.applecat.attachment.custom;

import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.attachment.AppleCatAttachments;

@EventBusSubscriber(modid = AppleCat.MOD_ID)
public class CatActionTrigger {

    @SubscribeEvent
    public static void onCatRightClick(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) { return; }
        if (!(event.getTarget() instanceof Cat cat)) { return; }
        if (!event.getItemStack().is(Items.APPLE)) { return; }

        CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);

        boolean active = !action.isActive();
        if (active) {
            action.setNoAiBeforeAction(cat.isNoAi());
            cat.setNoAi(true);
            cat.getNavigation().stop();
            cat.setDeltaMovement(0.0D, cat.getDeltaMovement().y, 0.0D);
        } else {
            cat.setNoAi(action.wasNoAiBeforeAction());
        }
        action.setActive(active);

        cat.setData(AppleCatAttachments.CAT_ACTION, action);
    }
}
