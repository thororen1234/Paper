package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class KickCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after KickCommand/kickPlayers(CommandSourceStack, Collection<ServerPlayer>, Component)/serverPlayer", "after KickCommand/kickPlayers(CommandSourceStack, Collection<ServerPlayer>, Component)/call disconnect", """
                    serverPlayer.connection.disconnect(reason, org.bukkit.event.player.PlayerKickEvent.Cause.KICK_COMMAND); // Paper - kick event cause
        """);
    }
}
