package net.strunk.applecat.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.strunk.applecat.AppleCat;

public class AppleCatItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AppleCat.MOD_ID);

    public static final DeferredItem<Item> WOODEN_SPOON = ITEMS.register("wooden_spoon",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
