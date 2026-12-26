package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultGameModeCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/serverPlayer", "after DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/call setGameMode", """
                        // Paper start - Expand PlayerGameModeChangeEvent
                        org.bukkit.event.player.PlayerGameModeChangeEvent event = serverPlayer.setGameMode(gameType, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, net.kyori.adventure.text.Component.empty());
                        if (event != null && event.isCancelled()) {
                            source.sendSuccess(() -> io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), false);
                        }
                        // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.replace("after DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/postfix_increment", "after DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/if [2/2]", "");
    }
}
