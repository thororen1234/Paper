package io.papermc.paper.transforms.net.minecraft.server.jsonrpc.methods;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlayerService/kick(MinecraftApi, List<PlayerService.KickDto>, ClientInfo)/call orElse", """
                        serverPlayer.connection.disconnect(kickDto.message.flatMap(Message::asComponent).orElse(DEFAULT_KICK_MESSAGE), org.bukkit.event.player.PlayerKickEvent.Cause.KICKED); // Paper - kick event cause
        """);
    }
}
