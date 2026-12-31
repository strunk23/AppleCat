package net.strunk.applecat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.strunk.applecat.entity.client.AppleCatRenderHandler;

import java.util.Objects;

@Mod(value = AppleCat.MOD_ID, dist = Dist.CLIENT)
public class AppleCatClient {
    public AppleCatClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        Objects.requireNonNull(container.getEventBus()).addListener(AppleCatRenderHandler::registerRenderStateModifiers);
        NeoForge.EVENT_BUS.register(AppleCatRenderHandler.class);
    }
}
