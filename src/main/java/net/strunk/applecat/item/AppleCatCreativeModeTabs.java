package net.strunk.applecat.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.strunk.applecat.AppleCat;

import java.util.function.Supplier;

public class AppleCatCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AppleCat.MOD_ID);

    public static final Supplier<CreativeModeTab> APPLECAT_CREATIVE_MODE_TAB = CREATIVE_MODE_TAB.register("applecat_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(AppleCatItems.WOODEN_SPOON.get()))
                    .title(Component.translatable("creativetab.applecat_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(AppleCatItems.WOODEN_SPOON);
                    }).build());

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TAB.register(bus);
    }
}
