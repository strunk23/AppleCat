package net.strunk.applecat.attachment.custom;

import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.attachment.AppleCatAttachments;

@EventBusSubscriber(modid = AppleCat.MOD_ID)
public class CatActionTrigger {

    @SubscribeEvent
    public static void onCatRightClick(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) { return; }
        if (!(event.getTarget() instanceof Cat cat)) { return; }
        if (cat.isBaby()) { return; }

        ItemStack heldStack = event.getItemStack();
        if (cat.hasData(AppleCatAttachments.CAT_ACTION)) {
            CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);
            if (action.isActive()) {
                if (heldStack.isEmpty() || heldStack.is(Items.APPLE)) {
                    giveAppleToPlayer(event);
                    action.setActive(false);
                    cat.setData(AppleCatAttachments.CAT_ACTION, action);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (!heldStack.is(Items.APPLE)) { return; }
        CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);
        action.setActive(true);
        if (!event.getEntity().getAbilities().instabuild) {
            heldStack.shrink(1);
        }
        cat.setData(AppleCatAttachments.CAT_ACTION, action);
        event.setCanceled(true);
    }

    private static void giveAppleToPlayer(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack heldStack = event.getItemStack();

        if (heldStack.is(Items.APPLE) && heldStack.getCount() < heldStack.getMaxStackSize()) {
            heldStack.grow(1);
            player.getInventory().setChanged();
            return;
        }

        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.APPLE) && stack.getCount() < stack.getMaxStackSize()) {
                stack.grow(1);
                player.getInventory().setChanged();
                return;
            }
        }

        if (heldStack.isEmpty()) {
            player.setItemInHand(event.getHand(), new ItemStack(Items.APPLE));
            return;
        }

        ItemStack apple = new ItemStack(Items.APPLE);
        if (!player.getInventory().add(apple)) {
            player.drop(apple, false);
        }
    }

    @SubscribeEvent
    public static void onCatDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return; }
        if (!cat.getData(AppleCatAttachments.CAT_ACTION).isActive()) { return; }

        cat.spawnAtLocation(Items.APPLE);
    }

    @SubscribeEvent
    public static void onAppleCatInFluid(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        if (cat.level().isClientSide() || !cat.isInFluidType()) { return; }
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return; }

        CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);
        if (!action.isActive()) { return; }

        action.setActive(false);
        cat.setData(AppleCatAttachments.CAT_ACTION, action);
        cat.spawnAtLocation(Items.APPLE);
    }
}
