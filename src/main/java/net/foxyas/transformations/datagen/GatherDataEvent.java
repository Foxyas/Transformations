package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = Transformations.MODID)
public class GatherDataEvent {


    @SubscribeEvent
    public static void gather(GatherDataRegistryEntriesEvent event) {

    }
}
