package net.foxyas.transformations.datagen.lang;

import net.foxyas.transformations.api.Transformation;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

public class ENLanguageProvider extends ModLanguageProvider {

    public ENLanguageProvider(PackOutput output) {
        super(output, "en_us");
    }

    @Override
    protected void addTranslations() {
//        addBlockFromId(Transformations.EXAMPLE_BLOCK);
//        addItemFromId(Transformations.EXAMPLE_ITEM);
//        add("itemGroup." + MODID, "Transformations");

        String exampleDescriptionId = Transformation.getDescriptionId(
                Identifier.fromNamespaceAndPath(MODID, "skin_changer_example"));
        add(exampleDescriptionId, "Skin Changer Example");
        add(exampleDescriptionId + ".description", "An example transformation that changes the player's skin.");

        String attributeDescriptionId = Transformation.getDescriptionId(
                Identifier.fromNamespaceAndPath(MODID, "skin_changer_with_attributes_example"));
        add(attributeDescriptionId, "Skin Changer With Attributes Example");
        add(attributeDescriptionId + ".description", "Changes the player's skin and attributes.");

        String playerModelDescriptionId = Transformation.getDescriptionId(
                Identifier.fromNamespaceAndPath(MODID, "player_model_example"));
        add(playerModelDescriptionId, "Player Model Example");
        add(playerModelDescriptionId + ".description", "Demonstrates a custom model renderer with attribute changes.");

        addCommand("transformation.unknown", "Unknown transformation");
        addCommand("transformation.set.success", "Set transformation %s for %s player(s).");
        addCommand("transformation.clear.success", "Cleared transformations for %s player(s).");
        addCommand("transformation.get.success", "%s: %s");
        addCommand("transformation.get.empty", "%s has no transformations.");

        addConfig("title", "Transformations Configs");
        addConfig("section.transformations.local.toml", "Transformations Configs");
        addConfig("section.transformations.local.toml.title", "Transformations Configs");
        addConfig("items", "Item List");
        addConfig("logDirtBlock", "Log Dirt Block");
        addConfig("magicNumberIntroduction", "Magic Number Text");
        addConfig("magicNumber", "Magic Number");
    }
}