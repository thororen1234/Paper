package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamemodeDefault implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CommandGamemodeDefault/a(CommandListenerWrapper, EnumGamemode)/not_equal_to", "before CommandGamemodeDefault/a(CommandListenerWrapper, EnumGamemode)/prefix_increment", """
                            // Paper start - handle event cancelling the change
                            org.bukkit.event.player.PlayerGameModeChangeEvent event = entityplayer.setGamemode(enumgamemode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, net.kyori.adventure.text.Component.text("Failed to set the gamemode of '" + entityplayer.getName() + "'", net.kyori.adventure.text.format.NamedTextColor.RED));
                            if (event != null && event.isCancelled()) {
                                commandlistenerwrapper.sendMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), false);
                                continue;
                            }
                            // Paper end
        """);
    }
}
