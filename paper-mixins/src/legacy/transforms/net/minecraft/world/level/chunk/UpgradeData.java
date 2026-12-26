package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UpgradeData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before UpgradeData/upgrade(LevelChunk)", """
            // Paper start - filter out relocated neighbour ticks
            // The lists are only supposed to contain ticks for the 1 radius neighbours of the chunk
            private static <T> void filterTickList(int chunkX, int chunkZ, List<SavedTick<T>> ticks) {
                for (java.util.Iterator<SavedTick<T>> iterator = ticks.iterator(); iterator.hasNext();) {
                    SavedTick<T> tick = iterator.next();
                    BlockPos tickPos = tick.pos();
                    int tickCX = tickPos.getX() >> 4;
                    int tickCZ = tickPos.getZ() >> 4;

                    int dist = Math.max(Math.abs(chunkX - tickCX), Math.abs(chunkZ - tickCZ));

                    if (dist != 1) {
                        LOGGER.warn("Neighbour tick '" + tick + "' serialized in chunk (" + chunkX + "," + chunkZ + ") is too far (" + tickCX + "," + tickCZ + ")");
                        iterator.remove();
                    }
                }
            }
            // Paper end - filter out relocated neighbour ticks

        """);
        //? if >= 1.21.3 {
        source.insert("before UpgradeData/upgrade(LevelChunk)/level", """
                // Paper start - filter out relocated neighbour ticks
                filterTickList(chunk.locX, chunk.locZ, this.neighborBlockTicks);
                filterTickList(chunk.locX, chunk.locZ, this.neighborFluidTicks);
                // Paper end - filter out relocated neighbour ticks

        """);
        //?} else {
        /*source.insert("after UpgradeData/upgrade(LevelChunk)/enhanced_for_loop", """

                // Paper start - filter out relocated neighbour ticks
                filterTickList(chunk.locX, chunk.locZ, this.neighborBlockTicks);
                filterTickList(chunk.locX, chunk.locZ, this.neighborFluidTicks);
                // Paper end - filter out relocated neighbour ticks
        """);
        *///?}
        source.insert("before UpgradeData/upgrade(LevelChunk)/logic", """
                UpgradeData.BlockFixers.values(); // Paper - force the class init so that we don't access CHUNKY_FIXERS before all BlockFixers are initialised
        """);
    }
}
