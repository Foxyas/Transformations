package net.foxyas.transformations.datagen.lang;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import net.foxyas.transformations.Transformations;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

public abstract class ModLanguageProvider extends LanguageProvider {
    protected static final String MODID = Transformations.MODID;

    protected ModLanguageProvider(PackOutput output, String locale) {
        super(output, locale);
    }

    protected void addBlockFromId(DeferredHolder<Block, ? extends Block> block) {
        addBlock(block, nameFromPath(block.getId().getPath()));
    }

    protected void addItemFromId(DeferredHolder<Item, ? extends Item> item) {
        addItem(item, nameFromPath(item.getId().getPath()));
    }

    protected <T extends EntityType<?>> void addEntityFromId(DeferredHolder<EntityType<?>, T> entity) {
        addEntityType(entity, nameFromPath(entity.getId().getPath()));
    }

    protected void addCommand(String key, String value) {
        add("commands." + MODID + "." + key, value);
    }

    protected void addMessage(String key, String value) {
        add("message." + MODID + "." + key, value);
    }

    protected void addTooltip(String key, String value) {
        add("tooltip." + MODID + "." + key, value);
    }

    protected void addGui(String key, String value) {
        add("gui." + MODID + "." + key, value);
    }

    protected void addConfig(String key, String value) {
        add(MODID + ".configuration." + key, value);
    }

    private static String nameFromPath(String path) {
        return Arrays.stream(path.split("_"))
                .map(word -> word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}