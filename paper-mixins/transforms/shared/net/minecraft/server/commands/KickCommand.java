package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class KickCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("KickCommand/kickPlayers(CommandSourceStack, Collection<ServerPlayer>, Component)/call disconnect", """
                        player.connection.disconnect(reason, org.bukkit.event.player.PlayerKickEvent.Cause.KICKED); // Paper - kick event cause
        """);
    }
}
