package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/serverPlayer", """
                final Collection<ServerPlayer> actualTargets = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/serverPlayer", "after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/call setRespawnPosition", """
                    // Paper start - PlayerSetSpawnEvent
                    if (serverPlayer.setRespawnPosition(resourceKey, pos, angle, true, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.COMMAND)) {
                        actualTargets.add(serverPlayer);
                    }
                    // Paper end
        """);
        source.insert("after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/enhanced_for_loop", """
                // Paper start
                if (actualTargets.isEmpty()) {
                    return 0;
                } else {
                    targets = actualTargets;
                }
                // Paper end
        """);
    }
}
