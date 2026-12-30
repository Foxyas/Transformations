package net.foxyas.transformations.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import java.util.List;

import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class TransformationCommand {
    private static final SimpleCommandExceptionType UNKNOWN_TRANSFORMATION =
            new SimpleCommandExceptionType(Component.literal("Unknown transformation"));

    private TransformationCommand() {}

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("transformation")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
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
                                                    () -> Component.literal("Set transformation " + key.identifier()
                                                            + " for " + players.size() + " player(s)."),
                                                    true);
                                            return players.size();
                                        })))));
    }
}
