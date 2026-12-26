package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameEventDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/sectionMinX", """
                // CraftBukkit start
                org.bukkit.event.world.GenericGameEvent apiEvent = new org.bukkit.event.world.GenericGameEvent(
                    org.bukkit.craftbukkit.CraftGameEvent.minecraftHolderToBukkit(gameEvent), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(center, this.level),
                    (context.sourceEntity() == null) ? null : context.sourceEntity().getBukkitEntity(), radius, !org.bukkit.Bukkit.isPrimaryThread());
                if (!apiEvent.callEvent()) {
                    return;
                }
                radius = apiEvent.getRadius();
                // CraftBukkit end
        """);
        source.replace("GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/call getChunkNow", """
                        ChunkAccess chunk = this.level.getChunkIfLoadedImmediately(chunkX, chunkZ); // Paper - Use getChunkIfLoadedImmediately
        """);
    }
}
