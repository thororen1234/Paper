package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandBanIp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandBanIp/b(CommandListenerWrapper, String, IChatBaseComponent)/call disconnect", """
                        entityplayer.playerConnection.disconnect(new ChatMessage("multiplayer.disconnect.ip_banned"), org.bukkit.event.player.PlayerKickEvent.Cause.IP_BANNED); // Paper - kick event cause
        """);
    }
}
