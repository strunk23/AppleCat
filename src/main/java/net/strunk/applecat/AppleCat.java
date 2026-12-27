package net.strunk.applecat;

import net.strunk.applecat.attachment.AppleCatAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(AppleCat.MOD_ID)
public class AppleCat {
    public static final String MOD_ID = "applecat";

    public AppleCat(IEventBus modEventBus) {
        AppleCatAttachments.register(modEventBus);
    }
}
