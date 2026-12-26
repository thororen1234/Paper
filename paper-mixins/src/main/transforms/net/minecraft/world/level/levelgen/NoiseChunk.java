package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("NoiseChunk/<init>(RandomState, Beardifier, NoiseGeneratorSettings, Aquifer.FluidPicker, Blender, DensityVolume)/call acquireDensityBufferPool", """
                    // Paper start - optimise chunk generation - use thread local allocator
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalAllocator = ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.acquire();
                    this.bufferPool = threadLocalAllocator == null ? randomState.acquireDensityBufferPool() : threadLocalAllocator;
                    // Paper end - optimise chunk generation - use thread local allocator
            """);
        } else {
            source.replace("NoiseChunk/<init>(RandomState, DensityVolume, ContextMap, DensityFunction, Aquifer.@Nullable Config, Aquifer.FluidPicker)/call acquireDensityBufferPool", """
                    // Paper start - optimise chunk generation - use thread local allocator
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalAllocator = ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.acquire();
                    this.bufferPool = threadLocalAllocator == null ? randomState.acquireDensityBufferPool() : threadLocalAllocator;
                    // Paper end - optimise chunk generation - use thread local allocator
            """);
            source.replace("before NoiseChunk/prepareColumn(int, int)/call sizeX", "after NoiseChunk/prepareColumn(int, int)/call sizeZ", """
                    column.surfaceGradientX = this.getColumnMaxY(Math.min(x + 1, this.volume.sizeX() - 1), z) - this.getColumnMaxY(Math.max(x - 1, 0), z); // Paper - diff on change - net.minecraft.world.level.levelgen.ChunkTerrainBuilder.noiseColumnProviderFor
                    column.surfaceGradientZ = this.getColumnMaxY(x, Math.min(z + 1, this.volume.sizeZ() - 1)) - this.getColumnMaxY(x, Math.max(z - 1, 0)); // Paper - diff on change - net.minecraft.world.level.levelgen.ChunkTerrainBuilder.noiseColumnProviderFor
            """);
            source.replace("NoiseChunk/prepareColumn(int, int)/call shouldScheduleFluidUpdate", """
                            if (noiseBlock != NoiseColumn.SOLID && this.aquifer.shouldScheduleFluidUpdate()) { // Paper - diff on change - net.minecraft.world.level.levelgen.ChunkTerrainBuilder.noiseColumnProviderFor
            """);
        }
        source.replace("NoiseChunk/close()/call releaseDensityBufferPool", """
                // Paper start - optimise chunk generation - use thread local allocator
                if (!(this.bufferPool instanceof ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalDensityBufferArena)) {
                    this.randomState.releaseDensityBufferPool(this.bufferPool);
                } else {
                    ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.release(threadLocalDensityBufferArena);
                }
                // Paper end - optimise chunk generation - use thread local allocator
        """);
    }
}
