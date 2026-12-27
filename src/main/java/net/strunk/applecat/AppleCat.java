package net.strunk.applecat;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.strunk.applecat.attachment.AppleCatAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.strunk.applecat.item.AppleCatItems;

@Mod(AppleCat.MOD_ID)
public class AppleCat {
    public static final String MOD_ID = "applecat";

    public AppleCat(IEventBus modEventBus) {
        AppleCatAttachments.register(modEventBus);
        AppleCatItems.register(modEventBus);

        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(AppleCatItems.WOODEN_SPOON);
        }
    }
}
