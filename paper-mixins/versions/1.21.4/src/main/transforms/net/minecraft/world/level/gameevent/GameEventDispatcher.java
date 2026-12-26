package io.papermc.paper.transforms.net.minecraft.world.level.gameevent;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameEventDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameEventDispatcher", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.craftbukkit.CraftGameEvent;
        import org.bukkit.craftbukkit.util.CraftLocation;
        import org.bukkit.event.world.GenericGameEvent;
        // CraftBukkit end

        """);
        source.insert("before GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/sectionPosCoord", """
                // CraftBukkit start
                GenericGameEvent apiEvent = new GenericGameEvent(CraftGameEvent.minecraftToBukkit(gameEvent.value()), CraftLocation.toBukkit(blockPos, this.level.getWorld()), (context.sourceEntity() == null) ? null : context.sourceEntity().getBukkitEntity(), notificationRadius, !Bukkit.isPrimaryThread());
                this.level.getCraftServer().getPluginManager().callEvent(apiEvent);
                if (apiEvent.isCancelled()) {
                    return;
                }
                notificationRadius = apiEvent.getRadius();
                // CraftBukkit end
        """);
        source.replace("GameEventDispatcher/post(Holder<GameEvent>, Vec3, GameEvent.Context)/chunkNow", """
                        ChunkAccess chunkNow = this.level.getChunkIfLoadedImmediately(i, i1); // Paper - Use getChunkIfLoadedImmediately
        """);
    }
}
