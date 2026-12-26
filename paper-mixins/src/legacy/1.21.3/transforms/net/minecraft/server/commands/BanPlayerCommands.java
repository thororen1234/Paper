package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BanPlayerCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BanPlayerCommands/banPlayers(CommandSourceStack, Collection<GameProfile>, Component)/call disconnect",
        //? if >= 1.21.4 {
            """
                            player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"), org.bukkit.event.player.PlayerKickEvent.Cause.BANNED); // Paper - kick event cause
        """);
        //?} else {
        /*    """
                            serverPlayer.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"), org.bukkit.event.player.PlayerKickEvent.Cause.BANNED); // Paper - kick event cause
        """);
        *///?}
    }
}
