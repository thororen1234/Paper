package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/serverPlayer", "after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/call setRespawnPosition", """
                    serverPlayer.setRespawnPosition(resourceKey, pos, angle, true, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.COMMAND); // Paper - PlayerSetSpawnEvent
        """);
    }
}
