package net.foxyas.transformations.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import java.util.List;
import java.util.stream.Collectors;

import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.datagen.registry.TransformationRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class TransformationCommand {
    private static final SimpleCommandExceptionType UNKNOWN_TRANSFORMATION =
            new SimpleCommandExceptionType(Component.translatable("commands.transformations.transformation.unknown"));

    private TransformationCommand() {}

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
                                                    .getFrom(context.getSource().getLevel(), key)
                                                    .orElseThrow(UNKNOWN_TRANSFORMATION::create);

                                            players.forEach(player -> ProcessTransformation.set(
                                                    player, List.of(transformation)));
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable(
                                                            "commands.transformations.transformation.set.success",
                                                            key.identifier().toString(), players.size()),
                                                    true);
                                            return players.size();
                                        }))))
                .then(Commands.literal("clear")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> {
                                    var players = EntityArgument.getPlayers(context, "targets");
                                    players.forEach(ProcessTransformation::clear);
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
                                    var transformations = ProcessTransformation.get(player);
                                    // Compare with equals: saved transformations are copies of the registry ones
                                    String names = transformations.stream()
                                            .map(value -> registry.entrySet().stream()
                                                    .filter(entry -> entry.getValue().equals(value))
                                                    .map(entry -> entry.getKey().identifier().toString())
                                                    .findFirst()
                                                    .orElse("?"))
                                            .collect(Collectors.joining(", "));
                                    context.getSource().sendSuccess(
                                            () -> names.isEmpty()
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