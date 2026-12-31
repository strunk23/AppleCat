package net.strunk.applecat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.strunk.applecat.attachment.AppleCatAttachments;
import net.strunk.applecat.item.AppleCatCreativeModeTabs;
import net.strunk.applecat.item.AppleCatItems;

@Mod(AppleCat.MOD_ID)
public class AppleCat {
    public static final String MOD_ID = "applecat";

    public AppleCat(IEventBus modEventBus, ModContainer modContainer) {
        AppleCatAttachments.register(modEventBus);
        AppleCatItems.register(modEventBus);
        AppleCatCreativeModeTabs.register(modEventBus);
    }
}
