package net.foxyas.transformations;

import com.mojang.logging.LogUtils;

import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.foxyas.transformations.registry.TransformationAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(Transformations.MODID)
public class Transformations {
    public static final String MODID = "transformations";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Transformations(IEventBus modEventBus, ModContainer modContainer) {
        BuiltinTransformationRenderers.register(modEventBus);
        TransformationAttachments.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }
}
