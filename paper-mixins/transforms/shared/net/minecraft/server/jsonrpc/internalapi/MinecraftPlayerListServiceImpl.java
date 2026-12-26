package io.papermc.paper.transforms.net.minecraft.server.jsonrpc.internalapi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftPlayerListServiceImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecraftPlayerListServiceImpl/remove(ServerPlayer, ClientInfo)/call remove", """
                // this.server().getPlayerList().remove(serverPlayer); // Paper - Let the disconnect handler remove the player
        """);
    }
}
