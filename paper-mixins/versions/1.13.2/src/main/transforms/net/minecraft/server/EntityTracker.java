package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityTracker/<init>(WorldServer)/call getPlayerList", "tail EntityTracker/<init>(WorldServer)", """
                this.trackingDistance = PlayerChunkMap.getFurthestViewableBlock(worldserver.spigotConfig.viewDistance); // Spigot
        """);
        source.replace("after EntityTracker/track(Entity)/use EntityAreaEffectCloud", "before EntityTracker/track(Entity)/use EntityEnderCrystal", """
                    this.addEntity(entity, 160, 10, true); // CraftBukkit
        """);
        source.replace("before EntityTracker/addEntity(Entity, int, int, boolean)", "head EntityTracker/addEntity(Entity, int, int, boolean)", """
            public void addEntity(Entity entity, int originalRange, int j, boolean flag) { // Spigot
                org.spigotmc.AsyncCatcher.catchOp( "entity track"); // Spigot
                int i = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, originalRange); // Spigot
        """);
        source.insert("head EntityTracker/untrackEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity untrack"); // Spigot
        """);
        source.replace("after EntityTracker/updatePlayers()/iterator", "before EntityTracker/updatePlayers()/block [2/7]", """
                world.timings.tracker1.startTiming(); // Paper
        """);
        source.insert("after EntityTracker/updatePlayers()/block [2/7]", """
                world.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before EntityTracker/updatePlayers()/i", """
                world.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("after EntityTracker/updatePlayers()/for_loop", """
                world.timings.tracker2.stopTiming(); // Paper
        """);
        source.insert("before EntityTracker/a(EntityPlayer)", """
            public void updatePlayer(EntityPlayer entityplayer) { a(entityplayer); } // Paper - OBFHELPER
        """);
    }
}
