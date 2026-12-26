package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MaterialSystem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MaterialSystem/buildSurface(RandomState, BiomeManager, WorldGenerationContext, ChunkAccess, NoiseChunk, MaterialRule, Set<Holder<Biome>>)", """
            // Paper start - optimise chunk generation
            private static final ThreadLocal<ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache> BUFFERS_FOR_BUILD_SURFACE = ThreadLocal.withInitial(() -> {
                return new ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache();
            });

            private static final ThreadLocal<ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache> BUFFERS_FOR_TOP_MATERIAL = ThreadLocal.withInitial(() -> {
                return new ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache();
            });
            // Paper end - optimise chunk generation

        """);
        source.insert("before MaterialSystem/buildSurface(RandomState, BiomeManager, WorldGenerationContext, ChunkAccess, NoiseChunk, MaterialRule, Set<Holder<Biome>>)/call compile", """
                context.moonrise$setDensityBufferAllocator(BUFFERS_FOR_BUILD_SURFACE.get().acquire()); // Paper - optimise chunk generation - provide a buffer allocator to significantly reduce memory allocations
        """);
        source.insert("tail MaterialSystem/buildSurface(RandomState, BiomeManager, WorldGenerationContext, ChunkAccess, NoiseChunk, MaterialRule, Set<Holder<Biome>>)", """
                BUFFERS_FOR_BUILD_SURFACE.get().release(); // Paper - optimise chunk generation
        """);
        source.insert("before MaterialSystem/topMaterial(MaterialRule, RandomState, WorldGenerationContext, Function<BlockPos, Holder<Biome>>, ChunkAccess, DensitySamplerSet, BlockPos, boolean)/call compile", """
                // Paper start - optimise chunk generation - provide a buffer allocator to significantly reduce memory allocations
                final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache topMaterialAllocator = BUFFERS_FOR_TOP_MATERIAL.get();
                context.moonrise$setDensityBufferAllocator(topMaterialAllocator == null ? null : topMaterialAllocator.acquire());
                BUFFERS_FOR_TOP_MATERIAL.set(null);
                // Paper end - optimise chunk generation
        """);
        source.insert("before MaterialSystem/topMaterial(MaterialRule, RandomState, WorldGenerationContext, Function<BlockPos, Holder<Biome>>, ChunkAccess, DensitySamplerSet, BlockPos, boolean)/call ofNullable", """
                // Paper start - optimise chunk generation
                final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator = context.moonrise$removeDensityBufferAllocator();
                if (allocator != null) {
                    allocator.release();
                    BUFFERS_FOR_TOP_MATERIAL.set(allocator);
                }
                // Paper end - optimise chunk generation
        """);
    }
}
