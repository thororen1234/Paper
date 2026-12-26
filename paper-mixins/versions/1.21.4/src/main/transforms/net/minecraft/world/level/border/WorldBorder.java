package io.papermc.paper.transforms.net.minecraft.world.level.border;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldBorder/long_literal", """
            public net.minecraft.server.level.ServerLevel world; // CraftBukkit
        """);
        source.insert("before WorldBorder/isWithinBounds(AABB)", """
            // Paper start - Bound treasure maps to world border
            private final BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();

            public boolean isBlockInBounds(int chunkX, int chunkZ) {
                this.mutPos.set(chunkX, 64, chunkZ);
                return this.isWithinBounds(this.mutPos);
            }

            public boolean isChunkInBounds(int chunkX, int chunkZ) {
                this.mutPos.set(((chunkX << 4) + 15), 64, (chunkZ << 4) + 15);
                return this.isWithinBounds(this.mutPos);
            }
            // Paper end - Bound treasure maps to world border

        """);
        source.insert("head WorldBorder/setCenter(double, double)", """
                // Paper start - Add worldborder events
                if (this.world != null) {
                    io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), new org.bukkit.Location(world.getWorld(), this.getCenterX(), 0, this.getCenterZ()), new org.bukkit.Location(world.getWorld(), x, 0, z));
                    if (!event.callEvent()) return;
                    x = event.getNewCenter().getX();
                    z = event.getNewCenter().getZ();
                }
                // Paper end - Add worldborder events
        """);
        source.insert("head WorldBorder/setSize(double)", """
                // Paper start - Add worldborder events
                if (this.world != null) {
                    io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE, getSize(), size, 0);
                    if (!event.callEvent()) return;
                    if (event.getType() == io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.STARTED_MOVE && event.getDuration() > 0) { // If changed to a timed transition
                        lerpSizeBetween(event.getOldSize(), event.getNewSize(), event.getDuration());
                        return;
                    }
                    size = event.getNewSize();
                }
                // Paper end - Add worldborder events
        """);
        source.insert("head WorldBorder/lerpSizeBetween(double, double, long)", """
                // Paper start - Add worldborder events
                if (this.world != null) {
                    io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type type;
                    if (oldSize == newSize) { // new size = old size
                        type = io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE; // Use INSTANT_MOVE because below it creates a Static border if they are equal.
                    } else {
                        type = io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.STARTED_MOVE;
                    }
                    io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), type, oldSize, newSize, time);
                    if (!event.callEvent()) return;
                    newSize = event.getNewSize();
                    time = event.getDuration();
                }
                // Paper end - Add worldborder events
        """);
        source.insert("head WorldBorder/addListener(BorderChangeListener)", """
                if (this.listeners.contains(listener)) return; // CraftBukkit
        """);
        source.insert("head WorldBorder/MovingBorderExtent/update()/block", """
                    if (world != null && this.getLerpRemainingTime() <= 0L) new io.papermc.paper.event.world.border.WorldBorderBoundsChangeFinishEvent(world.getWorld(), world.getWorld().getWorldBorder(), this.from, this.to, this.lerpDuration).callEvent(); // Paper - Add worldborder events
        """);
    }
}
