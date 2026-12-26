package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/serverPlayer", """
                final Collection<ServerPlayer> actualTargets = new java.util.ArrayList<>(); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/use serverPlayer", """
                    // Paper start - Add PlayerSetSpawnEvent
                    if (serverPlayer.setRespawnPosition(resourceKey, pos, angle, true, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.COMMAND)) {
                        actualTargets.add(serverPlayer);
                    }
                    // Paper end - Add PlayerSetSpawnEvent
        """);
        source.insert("after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/enhanced_for_loop", """
                // Paper start - Add PlayerSetSpawnEvent
                if (actualTargets.isEmpty()) {
                    return 0;
                }
                // Paper end - Add PlayerSetSpawnEvent
        """);
        source.replace("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/if", "after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/equal_to", """
                if (actualTargets.size() == 1) { // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/call next", """
                            "commands.spawnpoint.success.single", pos.getX(), pos.getY(), pos.getZ(), angle, string, actualTargets.iterator().next().getDisplayName() // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/use pos [3/3]", """
                        () -> Component.translatable("commands.spawnpoint.success.multiple", pos.getX(), pos.getY(), pos.getZ(), angle, string, actualTargets.size()), true // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/return", "tail SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)", """
                return actualTargets.size(); // Paper - Add PlayerSetSpawnEvent
        """);
    }
}
