package net.foxyas.transformations.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import java.util.List;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Transformations.MODID)
public final class TransformationCommand {
    private static final SimpleCommandExceptionType UNKNOWN_TRANSFORMATION =
            new SimpleCommandExceptionType(Component.translatable("commands.transformations.transformation.unknown"));

    private TransformationCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("transformation")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("set")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("transformation", IdentifierArgument.id())
                                        .suggests(SuggestionProviders.serverOnly((server, context, builder) ->
                                                SuggestionContext.suggestResource(
                                                        context.getSource().level().registryAccess()
                                                                .lookupOrThrow(TransformationRegistries.TRANSFORMATIONS)
                                                                .keySet(),
                                                        builder)))
                                        .executes(context -> {
                                            var players = EntityArgument.getPlayers(context, "targets");
                                            ResourceKey<Transformation> key = ResourceKey.create(
                                                    TransformationRegistries.TRANSFORMATIONS,
                                                    IdentifierArgument.getId(context, "transformation"));
                                            Transformation transformation = ProcessTransformation
                                                    .getTransformationFrom(context.getSource().getLevel(), key)
                                                    .orElseThrow(UNKNOWN_TRANSFORMATION::create);

                                            players.forEach(player -> ProcessTransformation.setTransformations(
                                                    player, List.of(transformation)));
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable(
                                                            "commands.transformations.transformation.set.success",
                                                            transformation.getTitle(key.identifier()), players.size()),
                                                    true);
                                            return players.size();
                                        }))))
                .then(Commands.literal("clear")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> {
                                    var players = EntityArgument.getPlayers(context, "targets");
                                    players.forEach(ProcessTransformation::clearTransformationOf);
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable(
                                                    "commands.transformations.transformation.clear.success",
                                                    players.size()),
                                            true);
                                    return players.size();
                                })))
                .then(Commands.literal("get")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> {
                                    var player = EntityArgument.getPlayer(context, "target");
                                    var registry = context.getSource().getLevel().registryAccess()
                                            .lookupOrThrow(TransformationRegistries.TRANSFORMATIONS);
                                    var transformations = ProcessTransformation.getTransformation(player);
                                    // Compare with equals: saved transformations are copies of the registry ones
                                    MutableComponent names = Component.empty();
                                    boolean first = true;
                                    for (Transformation value : transformations) {
                                        Component title = registry.entrySet().stream()
                                                .filter(entry -> entry.getValue().equals(value))
                                                .map(entry -> value.getTitle(entry.getKey().identifier()))
                                                .findFirst()
                                                .orElse(Component.literal("?"));
                                        if (!first) {
                                            names.append(", ");
                                        }
                                        names.append(title);
                                        first = false;
                                    }
                                    context.getSource().sendSuccess(
                                            () -> transformations.isEmpty()
                                                    ? Component.translatable(
                                                    "commands.transformations.transformation.get.empty",
                                                    player.getScoreboardName())
                                                    : Component.translatable(
                                                    "commands.transformations.transformation.get.success",
                                                    player.getScoreboardName(), names),
                                            false);
                                    return transformations.size();
                                }))));
    }
}