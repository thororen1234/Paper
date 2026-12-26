package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerCommandSuggestionsProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before ServerCommandSuggestionsProvider/tryProcessRequest()/call get", """
                                // Paper start - Handle non-recoverable exceptions
                                if (!parse.getExceptions().isEmpty()
                                    && parse.getExceptions().values().stream().anyMatch(e -> e instanceof io.papermc.paper.brigadier.TagParseCommandSyntaxException)) {
                                    this.player.connection.disconnect(net.minecraft.network.chat.Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                                    return;
                                }
                                // Paper end - Handle non-recoverable exceptions
            """);
            source.replace("ServerCommandSuggestionsProvider/tryProcessRequest()/call complete", """
                                // Paper start - Option to disable sending of namespaced commands
                                dispatcher.getCompletionSuggestions(parse).thenAccept(suggestions -> {
                                    if (!org.spigotmc.SpigotConfig.sendNamespaced && suggestions.getRange().getStart() <= 1) {
                                        suggestions.getList().removeIf(suggestion -> suggestion.getText().contains(":"));
                                    }
                                    request.future.complete(limitSuggestionCount(suggestions));
                                });
                                // Paper end - Option to disable sending of namespaced commands
            """);
        } else {
            source.insert("before ServerCommandSuggestionsProvider/tryProcessRequest()/call get", """
                                // Paper start - Handle non-recoverable exceptions
                                if (!result.parseResults().getExceptions().isEmpty()
                                    && result.parseResults().getExceptions().values().stream().anyMatch(e -> e instanceof io.papermc.paper.brigadier.TagParseCommandSyntaxException)) {
                                    this.player.connection.disconnect(net.minecraft.network.chat.Component.translatable("disconnect.spam"), org.bukkit.event.player.PlayerKickEvent.Cause.SPAM);
                                    return;
                                }
                                // Paper end - Handle non-recoverable exceptions
            """);
            source.replace("ServerCommandSuggestionsProvider/tryProcessRequest()/call complete", """
                                // Paper start - Option to disable sending of namespaced commands
                                result.computeSuggestions().thenAccept(suggestions -> {
                                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().commands.sendNamespacedCommands && suggestions.getRange().getStart() <= 1) {
                                        suggestions.getList().removeIf(suggestion -> suggestion.getText().contains(":"));
                                    }
                                    request.future.complete(limitSuggestionCount(suggestions));
                                });
                                // Paper end - Option to disable sending of namespaced commands
            """);
        }
    }
}
