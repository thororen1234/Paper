package io.papermc.paper.transforms.net.minecraft.server.jsonrpc.methods;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IpBanlistService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IpBanlistService/add(MinecraftApi, List<IpBanlistService.IncomingIpBanDto>, ClientInfo)/call disconnect", """
                    .forEach(player -> player.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned"), org.bukkit.event.player.PlayerKickEvent.Cause.IP_BANNED)); // Paper - kick event cause
        """);
        source.replace("IpBanlistService/set(MinecraftApi, List<IpBanlistService.IpBanDto>, ClientInfo)/call disconnect", """
                    .forEach(player -> player.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned"), org.bukkit.event.player.PlayerKickEvent.Cause.IP_BANNED)); // Paper - kick event cause
        """);
    }
}
