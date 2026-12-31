package net.strunk.applecat.attachment.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.attachment.AppleCatAttachments;
import net.strunk.applecat.item.AppleCatItems;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = AppleCat.MOD_ID)
public class CatActionTrigger {
    private static final long CAT_PURR_DURATION_TICKS = 60L;
    private static final Map<Cat, Long> catPurrEndTicks = new WeakHashMap<>();

    @SubscribeEvent
    public static void onCatRightClick(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) { return; }
        if (!(event.getTarget() instanceof Cat cat)) { return; }
        if (cat.isBaby()) { return; }

        ItemStack heldStack = event.getItemStack();
        CatActionAttachment action = getActiveAction(cat);
        if (action != null) {
            if (cat.isOwnedBy(event.getEntity()) && (heldStack.isEmpty() || heldStack.is(Items.APPLE))) {
                giveAppleToPlayer(event);
                action.setActive(false);
                cat.setData(AppleCatAttachments.CAT_ACTION, action);
                event.setCanceled(true);
            }
            return;
        }

        if (!heldStack.is(Items.APPLE) || !cat.isTame() || !cat.isOwnedBy(event.getEntity())) { return; }
        action = cat.getData(AppleCatAttachments.CAT_ACTION);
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

        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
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
            player.drop(apple, false, Prediction.PREDICTED);
        }
    }

    @SubscribeEvent
    public static void onCatDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        if (getActiveAction(cat) == null) { return; }

        cat.spawnAtLocation((ServerLevel) cat.level(), Items.APPLE);
    }

    @SubscribeEvent
    public static void onCatHurt(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        CatActionAttachment action = getActiveAction(cat);
        if (action == null) { return; }

        exitAppleCat(action, cat);
    }

    @SubscribeEvent
    public static void onAppleCatInFluid(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Cat cat)) { return; }
        if (cat.level().isClientSide()) { return; }

        CatActionAttachment action = getActiveAction(cat);
        if (action == null) { return; }
        if (cat.isTame() && !cat.isInFluidType()) { return; }

        exitAppleCat(action, cat);
    }

    @SubscribeEvent
    public static void onWoodenSpoonClick(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Cat cat)) { return; }
        if (!event.getItemStack().is(AppleCatItems.WOODEN_SPOON.get())) { return; }
        if (getActiveAction(cat) == null) { return; }

        if (!cat.isOwnedBy(event.getEntity())) {
            event.getEntity().swing(event.getHand(), SwingAnimation.DEFAULT, false);
        }
        if (event.getLevel().isClientSide()) { return; }

        playCatPurr(cat);
    }

    private static void playCatPurr(Cat cat) {
        long currentTick = cat.level().getGameTime();
        if (catPurrEndTicks.getOrDefault(cat, 0L) > currentTick) { return; }

        catPurrEndTicks.put(cat, currentTick + CAT_PURR_DURATION_TICKS);
        cat.makeSound(SoundEvents.CAT_PURR_BABY.value());
    }

    private static CatActionAttachment getActiveAction(Cat cat) {
        if (!cat.hasData(AppleCatAttachments.CAT_ACTION)) { return null; }
        CatActionAttachment action = cat.getData(AppleCatAttachments.CAT_ACTION);
        return action.isActive() ? action : null;
    }

    private static void exitAppleCat(CatActionAttachment action, Cat cat) {
        action.setActive(false);
        cat.setData(AppleCatAttachments.CAT_ACTION, action);
        cat.spawnAtLocation((ServerLevel) cat.level(), Items.APPLE);
    }
}
