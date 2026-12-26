package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BanIpCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BanIpCommands/banIp(CommandSourceStack, String, Component)/serverPlayer", "after BanIpCommands/banIp(CommandSourceStack, String, Component)/call disconnect", """
                        serverPlayer.connection.disconnect(new TranslatableComponent("multiplayer.disconnect.ip_banned"), org.bukkit.event.player.PlayerKickEvent.Cause.IP_BANNED); // Paper - kick event cause
        """);
    }
}
