package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameModeCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GameModeCommand/setGameMode(CommandSourceStack, ServerPlayer, GameType)/call setGameMode", """
                // Paper start - Expand PlayerGameModeChangeEvent
                return setGameMode(source, player, type, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.COMMAND);
            }

            public static boolean setGameMode(final CommandSourceStack source, final ServerPlayer player, final GameType type, final org.bukkit.event.player.PlayerGameModeChangeEvent.Cause cause) {
                org.bukkit.event.player.PlayerGameModeChangeEvent event = player.setGameMode(type, cause, null);
                if (event != null && !event.isCancelled()) {
                    // Paper end - Expand PlayerGameModeChangeEvent
        """);
        source.insert("before GameModeCommand/setGameMode(CommandSourceStack, ServerPlayer, GameType)/block [3/3]", """
                    // Paper start - Expand PlayerGameModeChangeEvent
                } else if (event != null && event.cancelMessage() != null) {
                    source.sendSuccess(() -> io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), true);
                    return false;
                    // Paper end - Expand PlayerGameModeChangeEvent
        """);
    }
}
