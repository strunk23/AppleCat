package net.strunk.applecat.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.strunk.applecat.AppleCat;
import net.strunk.applecat.entity.client.AppleCatModel;
import net.strunk.applecat.entity.client.IAppleCatModel;

@EventBusSubscriber(modid = AppleCat.MOD_ID)
public class ModEventBusEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AppleCatModel.LAYER_LOCATION, IAppleCatModel::createBodyLayer);
    }
}
