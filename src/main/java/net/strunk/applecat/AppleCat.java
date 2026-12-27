package net.strunk.applecat;

import net.strunk.applecat.attachment.AppleCatAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

@Mod(AppleCat.MOD_ID)
public class AppleCat {
    public static final String MOD_ID = "applecat";

    public AppleCat(IEventBus modEventBus, ModContainer modContainer) {
        AppleCatAttachments.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
