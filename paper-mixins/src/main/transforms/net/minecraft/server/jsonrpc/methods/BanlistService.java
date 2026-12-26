package io.papermc.paper.transforms.net.minecraft.server.jsonrpc.methods;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BanlistService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BanlistService/add(MinecraftApi, List<BanlistService.UserBanDto>, ClientInfo)/call disconnect", """
                            player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"), org.bukkit.event.player.PlayerKickEvent.Cause.BANNED); // Paper - kick event cause
        """);
        source.replace("BanlistService/set(MinecraftApi, List<BanlistService.UserBanDto>, ClientInfo)/call disconnect", """
                        player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"), org.bukkit.event.player.PlayerKickEvent.Cause.BANNED); // Paper - kick event cause
        """);
    }
}
