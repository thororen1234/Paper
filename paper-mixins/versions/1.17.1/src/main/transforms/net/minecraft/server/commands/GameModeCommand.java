package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameModeCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GameModeCommand/setMode(CommandContext<CommandSourceStack>, Collection<ServerPlayer>, GameType)/if", "after GameModeCommand/setMode(CommandContext<CommandSourceStack>, Collection<ServerPlayer>, GameType)/parenthesized", """
                    // Paper start - extend PlayerGameModeChangeEvent
                    org.bukkit.event.player.PlayerGameModeChangeEvent event = serverPlayer.setGameMode(gameMode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.COMMAND, net.kyori.adventure.text.Component.empty());
                    if (event != null && !event.isCancelled()) {
        """);
        source.insert("after GameModeCommand/setMode(CommandContext<CommandSourceStack>, Collection<ServerPlayer>, GameType)/prefix_increment", """
                    } else if (event != null && event.cancelMessage() != null) {
                        context.getSource().sendSuccess(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), true);
                        // Paper end
        """);
    }
}
