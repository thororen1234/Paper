package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, Coordinates)/call setRespawnPosition", "after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, Coordinates)/call track", """
                    // Paper start - Add PlayerSetSpawnEvent
                    if (target.setRespawnPosition(respawnConfig, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.COMMAND)) {
                        tracker.track(target);
                    }
                    // Paper end - Add PlayerSetSpawnEvent
        """);
    }
}
