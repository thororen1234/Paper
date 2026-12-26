package io.papermc.paper.transforms.net.minecraft.world.level.border;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldBorder/isWithinBounds(BlockPos)", """

            // Paper start
            private final BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
            public boolean isBlockInBounds(int chunkX, int chunkZ) {
                this.mutPos.set(chunkX, 64, chunkZ);
                return this.isWithinBounds(this.mutPos);
            }
            public boolean isChunkInBounds(int chunkX, int chunkZ) {
                this.mutPos.set(((chunkX << 4) + 15), 64, (chunkZ << 4) + 15);
                return this.isWithinBounds(this.mutPos);
            }
            // Paper end
        """);
        source.replace("head WorldBorder/setCenter(double, double)", "before WorldBorder/setCenter(double, double)/call onCenterChange", """
                // Paper start
                io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), new org.bukkit.Location(world.getWorld(), this.getCenterX(), 0, this.getCenterZ()), new org.bukkit.Location(world.getWorld(), x, 0, z));
                if (!event.callEvent()) return;
                this.centerX = event.getNewCenter().getX();
                this.centerZ = event.getNewCenter().getZ();
                // Paper end
        """);
        source.replace("WorldBorder/setCenter(double, double)/call onBorderCenterSet", """
                    iworldborderlistener.onBorderCenterSet(this, event.getNewCenter().getX(), event.getNewCenter().getZ()); // Paper
        """);
        source.replace("head WorldBorder/setSize(double)", "before WorldBorder/setSize(double)/iterator", """
                // Paper start
                io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE, getSize(), size, 0);
                if (!event.callEvent()) return;
                if (event.getType() == io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.STARTED_MOVE && event.getDuration() > 0) { // If changed to a timed transition
                    lerpSizeBetween(event.getOldSize(), event.getNewSize(), event.getDuration());
                    return;
                }
                this.extent = new WorldBorder.StaticBorderExtent(event.getNewSize());
                // Paper end
        """);
        source.replace("WorldBorder/setSize(double)/call onBorderSizeSet", """
                    iworldborderlistener.onBorderSizeSet(this, event.getNewSize()); // Paper
        """);
        source.replace("head WorldBorder/lerpSizeBetween(double, double, long)", "after WorldBorder/lerpSizeBetween(double, double, long)/equal_to", """
                // Paper start
                io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type type;
                if (fromSize == toSize) { // new size = old size
                    type = io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE; // Use INSTANT_MOVE because below it creates a Static border if they are equal.
                } else {
                    type = io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent.Type.STARTED_MOVE;
                }
                io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent event = new io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent(world.getWorld(), world.getWorld().getWorldBorder(), type, fromSize, toSize, time);
                if (!event.callEvent()) return;
                this.extent = (WorldBorder.BorderExtent) (fromSize == event.getNewSize() ? new WorldBorder.StaticBorderExtent(event.getNewSize()) : new WorldBorder.MovingBorderExtent(fromSize, event.getNewSize(), event.getDuration()));
                // Paper end
        """);
        source.replace("WorldBorder/lerpSizeBetween(double, double, long)/call onBorderSizeLerping", """
                    iworldborderlistener.onBorderSizeLerping(this, fromSize, event.getNewSize(), event.getDuration()); // Paper
        """);
        source.insert("head WorldBorder/MovingBorderExtent/update()/block", """
                    if (this.getLerpRemainingTime() <= 0L) new io.papermc.paper.event.world.border.WorldBorderBoundsChangeFinishEvent(world.getWorld(), world.getWorld().getWorldBorder(), this.from, this.to, this.lerpDuration).callEvent(); // Paper
        """);
    }
}
