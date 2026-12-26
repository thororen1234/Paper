package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MaterialRuleContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MaterialRuleContext/modifiers [1/30]", """
        public final class MaterialRuleContext implements ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ChunkGenMaterialRuleContext { // Paper - optimise chunk generation
        """);
        if (source.version().equals("26.3")) {
            source.insert("after MaterialRuleContext/stoneDepthAbove", """
                // Paper start - optimise chunk generation
                private ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator;

                @Override
                public final void moonrise$setDensityBufferAllocator(final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator) {
                    this.allocator = allocator;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache moonrise$removeDensityBufferAllocator() {
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache ret = this.allocator;
                    this.allocator = null;
                    return ret;
                }
                // Paper end - optimise chunk generation
            """);
            source.replace("MaterialRuleContext/getDensitiesInChunk(DensityFunction, boolean)/call size", """
                        // Paper start - optimise chunk generation
                        // The allocations here are huge (typically 16x16x(1/2 world height)), and avoidable with pooling.
                        DensityBuffer buffer = this.allocator == null ? DensityBuffer.createUnpooled(this.expectedVolume.size()) : this.allocator.allocate(this.expectedVolume.size());
                        // Paper end - optimise chunk generation
            """);
        } else {
            source.insert("after MaterialRuleContext/stoneDepthAbove", """
                public final net.minecraft.server.level.ServerLevel serverLevel; // Paper - Flat bedrock generator settings

                // Paper start - optimise chunk generation
                private ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator;

                @Override
                public final void moonrise$setDensityBufferAllocator(final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator) {
                    this.allocator = allocator;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache moonrise$getDensityBufferAllocator() {
                    return this.allocator;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache moonrise$removeDensityBufferAllocator() {
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache ret = this.allocator;
                    this.allocator = null;
                    return ret;
                }
                // Paper end - optimise chunk generation
            """);
            source.insert("before MaterialRuleContext/<init>(MaterialSystem, RandomState, DensityVolume, DensitySamplerSet, BiomeResolver, Set<Holder<Biome>>)/block", """
                    , final net.minecraft.server.level.ServerLevel serverLevel // Paper - Flat bedrock generator settings
            """);
            source.insert("before MaterialRuleContext/<init>(MaterialSystem, RandomState, DensityVolume, DensitySamplerSet, BiomeResolver, Set<Holder<Biome>>)/use system", """
                    this.serverLevel = serverLevel; // Paper - Flat bedrock generator settings
            """);
            source.replace("MaterialRuleContext/PrefillableDensityGetter/prefillIfNeeded()/call size", """
                            // Paper start - optimise chunk generation
                            // The allocations here are huge (typically 16x16x(1/2 world height)), and avoidable with pooling.
                            final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator = MaterialRuleContext.this.allocator;
                            this.prefillBuffer = allocator == null ? DensityBuffer.createUnpooled(this.prefillVolume.size()) : allocator.allocate(this.prefillVolume.size());
                            // Paper end - optimise chunk generation
            """);
        }
    }
}
