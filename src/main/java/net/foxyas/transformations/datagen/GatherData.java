package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.datagen.lang.ENLanguageProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = Transformations.MODID)
public final class GatherData {
    private GatherData() {}

    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        TransformationsProvider.gather(event);
    }

    @SubscribeEvent
    public static void gatherClient(GatherDataEvent.Client event) {
        event.addProvider(ENLanguageProvider::new);
    }
}
