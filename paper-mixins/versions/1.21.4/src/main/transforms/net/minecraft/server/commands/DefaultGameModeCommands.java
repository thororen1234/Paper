package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultGameModeCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/call setGameMode", "after DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/postfix_increment", """
                        // Paper start - Expand PlayerGameModeChangeEvent
                        org.bukkit.event.player.PlayerGameModeChangeEvent event = serverPlayer.setGameMode(gamemode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, net.kyori.adventure.text.Component.empty());
                        if (event != null && event.isCancelled()) {
                            commandSource.sendSuccess(() -> io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), false);
        """);
        source.insert("tail DefaultGameModeCommands/setMode(CommandSourceStack, GameType)/block [3/4]", """
                        // Paper end - Expand PlayerGameModeChangeEvent
                            i++;
        """);
    }
}
