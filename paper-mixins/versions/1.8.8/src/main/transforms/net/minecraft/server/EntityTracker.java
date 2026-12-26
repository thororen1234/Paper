package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head EntityTracker/addEntity(Entity, int, int, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity track"); // Spigot
                i = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, i); // Spigot
        """);
        source.insert("after EntityTracker/addEntity(Entity, int, int, boolean)/plus", """
                    final int finalI = i; // CraftBukkit - fix decompile error
        """);
        source.replace("head EntityTracker/addEntity(Entity, int, int, boolean)/anonymous/a()", "after EntityTracker/addEntity(Entity, int, int, boolean)/anonymous/a()/s", """
                            String s = "Once per " + finalI + " ticks"; // CraftBukkit
        """);
        source.replace("before EntityTracker/addEntity(Entity, int, int, boolean)/anonymous/a()/if", "after EntityTracker/addEntity(Entity, int, int, boolean)/anonymous/a()/equal_to", """
                            if (finalI == Integer.MAX_VALUE) { // CraftBukkit
        """);
        source.insert("head EntityTracker/untrackEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp( "entity untrack"); // Spigot
        """);
    }
}
