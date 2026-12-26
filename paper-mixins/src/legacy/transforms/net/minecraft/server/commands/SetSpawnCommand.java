package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetSpawnCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/while_loop", """
                final Collection<ServerPlayer> actualTargets = new java.util.ArrayList<>(); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/use org",
            //?} else {
            /*"SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/call setRespawnPosition",
            *///?}
            """
                    // Paper start - Add PlayerSetSpawnEvent
                    if (entityplayer.setRespawnPosition(resourcekey, pos, angle, true, false, com.destroystokyo.paper.event.player.PlayerSetSpawnEvent.Cause.COMMAND)) {
                        actualTargets.add(entityplayer);
                    }
                    // Paper end - Add PlayerSetSpawnEvent
        """);
        source.insert("after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/while_loop", """
                // Paper start - Add PlayerSetSpawnEvent
                if (actualTargets.isEmpty()) {
                    return 0;
                }
                // Paper end - Add PlayerSetSpawnEvent
        """);
        source.replace("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/if", "after SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/equal_to", """
                if (actualTargets.size() == 1) { // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/call getDisplayName", """
                        return Component.translatable("commands.spawnpoint.success.single", pos.getX(), pos.getY(), pos.getZ(), angle, s, ((ServerPlayer) actualTargets.iterator().next()).getDisplayName()); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("head SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/block [6/6]", "tail SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/block [6/6]", """
                        return Component.translatable("commands.spawnpoint.success.multiple", pos.getX(), pos.getY(), pos.getZ(), angle, s, actualTargets.size()); // Paper - Add PlayerSetSpawnEvent
        """);
        source.replace("before SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)/return [3/3]", "tail SetSpawnCommand/setSpawn(CommandSourceStack, Collection<ServerPlayer>, BlockPos, float)", """
                return actualTargets.size(); // Paper - Add PlayerSetSpawnEvent
        """);
    }
}
