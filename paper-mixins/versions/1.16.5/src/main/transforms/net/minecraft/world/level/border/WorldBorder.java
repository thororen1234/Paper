package io.papermc.paper.transforms.net.minecraft.world.level.border;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapes", """
        import io.papermc.paper.event.world.border.WorldBorderBoundsChangeFinishEvent; // Paper
        import io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent; // Paper
        import io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent; // Paper
        """);
        source.insert("after WorldBorder/long_literal", """
            public net.minecraft.server.level.WorldServer world; // CraftBukkit
        """);
        source.insert("before WorldBorder/a(BlockPosition)", """
            public final boolean isInBounds(BlockPosition blockposition) { return this.a(blockposition); } // Paper - OBFHELPER
        """);
        source.insert("after WorldBorder/a(BlockPosition)", """

            // Paper start
            private final BlockPosition.MutableBlockPosition mutPos = new BlockPosition.MutableBlockPosition();
            public boolean isBlockInBounds(int chunkX, int chunkZ) {
                this.mutPos.setValues(chunkX, 64, chunkZ);
                return this.isInBounds(this.mutPos);
            }
            public boolean isChunkInBounds(int chunkX, int chunkZ) {
                this.mutPos.setValues(((chunkX << 4) + 15), 64, (chunkZ << 4) + 15);
                return this.isInBounds(this.mutPos);
            }
            // Paper end
        """);
        source.insert("before WorldBorder/a(AxisAlignedBB)", """
            public final boolean isInBounds(AxisAlignedBB aabb) { return this.a(aabb); } // Paper - OBFHELPER
        """);
        source.insert("before WorldBorder/c()", """
            public final VoxelShape asVoxelShape(){ return c();} // Paper - OBFHELPER
        """);
        source.replace("head WorldBorder/setCenter(double, double)", "before WorldBorder/setCenter(double, double)/call k", """
                // Paper start
                WorldBorderCenterChangeEvent event = new WorldBorderCenterChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), new org.bukkit.Location(world.getWorld(), this.getCenterX(), 0, this.getCenterZ()), new org.bukkit.Location(world.getWorld(), d0, 0, d1));
                if (!event.callEvent()) return;
                this.g = event.getNewCenter().getX();
                this.h = event.getNewCenter().getZ();
                // Paper end
        """);
        source.replace("WorldBorder/setCenter(double, double)/call a", """
                    iworldborderlistener.a(this, event.getNewCenter().getX(), event.getNewCenter().getZ()); // Paper
        """);
        source.replace("head WorldBorder/setSize(double)", "before WorldBorder/setSize(double)/call l", """
                // Paper start
                WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE, getSize(), d0, 0);
                if (!event.callEvent()) return;
                if (event.getType() == WorldBorderBoundsChangeEvent.Type.STARTED_MOVE && event.getDuration() > 0) { // If changed to a timed transition
                    transitionSizeBetween(event.getOldSize(), event.getNewSize(), event.getDuration());
                    return;
                }
                this.j = new WorldBorder.d(event.getNewSize());
                // Paper end
        """);
        source.replace("WorldBorder/setSize(double)/call a", """
                    iworldborderlistener.a(this, event.getNewSize()); // Paper
        """);
        source.replace("head WorldBorder/transitionSizeBetween(double, double, long)", "before WorldBorder/transitionSizeBetween(double, double, long)/call l", """
                // Paper start
                WorldBorderBoundsChangeEvent.Type type;
                if (d0 == d1) { // new size = old size
                    type = WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE; // Use INSTANT_MOVE because below it creates a Static border if they are equal.
                } else {
                    type = WorldBorderBoundsChangeEvent.Type.STARTED_MOVE;
                }
                WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), type, d0, d1, i);
                if (!event.callEvent()) return;
                this.j = (WorldBorder.a) (d0 == event.getNewSize() ? new WorldBorder.d(event.getNewSize()) : new WorldBorder.b(d0, event.getNewSize(), event.getDuration()));
                // Paper end
        """);
        source.replace("WorldBorder/transitionSizeBetween(double, double, long)/call a", """
                    iworldborderlistener.a(this, d0, event.getNewSize(), event.getDuration()); // Paper
        """);
        source.insert("head WorldBorder/a(IWorldBorderListener)", """
                if (a.contains(iworldborderlistener)) return; // CraftBukkit
        """);
        source.replace("before WorldBorder/b/b", "after WorldBorder/b/c", """
                private final double b; public final double getOldSize() { return this.b; } // Paper - OBFHELPER
                private final double c; public final double getNewSize() { return this.c; } // Paper - OBFHELPER
        """);
        source.replace("after WorldBorder/b/e", "after WorldBorder/b/f", """
                private final double f; public final double getDuration() { return this.f; } // Paper - OBFHELPER
        """);
        source.insert("head WorldBorder/b/l()/block", """
                    if (this.getLerpTimeRemaining() <= 0L) new WorldBorderBoundsChangeFinishEvent(world.getWorld(), world.getWorld().getWorldBorder(), getOldSize(), getNewSize(), getDuration()).callEvent(); // Paper
        """);
        source.insert("tail WorldBorder/a/g()", """
                default long getLerpTimeRemaining() { return g(); } // Paper - OBFHELPER
        """);
    }
}
