package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamemode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CommandGamemode/a(CommandContext<CommandListenerWrapper>, Collection<EntityPlayer>, EnumGamemode)/not_equal_to", "before CommandGamemode/a(CommandContext<CommandListenerWrapper>, Collection<EntityPlayer>, EnumGamemode)/call getSource", """
                        // Paper start - handle event cancelling the change
                        org.bukkit.event.player.PlayerGameModeChangeEvent event = entityplayer.setGamemode(enumgamemode, org.bukkit.event.player.PlayerGameModeChangeEvent.Cause.COMMAND, net.kyori.adventure.text.Component.text("Failed to set the gamemode of '" + entityplayer.getName() + "'", net.kyori.adventure.text.format.NamedTextColor.RED));
                        if (event != null && event.isCancelled()) {
                            commandcontext.getSource().sendMessage(io.papermc.paper.adventure.PaperAdventure.asVanilla(event.cancelMessage()), false);
                            continue;
                        }
                        // Paper end
        """);
    }
}
