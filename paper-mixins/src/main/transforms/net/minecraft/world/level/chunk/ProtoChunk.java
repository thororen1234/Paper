package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProtoChunk/use ChunkAccess", """
        public class ProtoChunk extends ChunkAccess implements ca.spottedleaf.moonrise.patches.getblock.GetBlockChunk { // Paper - get block chunk optimisation
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ProtoChunk/noiseBiomeChunk", "    public boolean upgradedFullChunk; // Paper\n");
        }
        source.insert("after ProtoChunk/fluidTicks", """
            // Paper start - get block chunk optimisation
            private static final BlockState AIR_BLOCKSTATE = Blocks.AIR.defaultBlockState();
            private static final FluidState AIR_FLUIDSTATE = Fluids.EMPTY.defaultFluidState();
            private static final BlockState VOID_AIR_BLOCKSTATE = Blocks.VOID_AIR.defaultBlockState();
            private final int minSection;
            private final int maxSection;

            @Override
            public BlockState moonrise$getBlock(final int x, final int y, final int z) {
                final int sectionY = (y >> 4) - this.minSection;

                final LevelChunkSection[] sections = this.sections;
                if (sectionY < 0 || sectionY >= sections.length) {
                    return VOID_AIR_BLOCKSTATE;
                }

                final LevelChunkSection section = sections[sectionY];

                if (!section.hasOnlyAir()) {
                    final int index = (x & 15) | ((z & 15) << 4) | ((y & 15) << (4+4));
                    return section.getStates().get(index);
                }

                return AIR_BLOCKSTATE;
            }

            @Override
            public FluidState moonrise$getFluid(final int x, final int y, final int z) {
                final int sectionY = (y >> 4) - this.minSection;

                final LevelChunkSection[] sections = this.sections;
                if (sectionY < 0 || sectionY >= sections.length) {
                    return AIR_FLUIDSTATE;
                }

                final LevelChunkSection section = sections[sectionY];

                if (!section.hasOnlyAir()) {
                    final int index = (x & 15) | ((z & 15) << 4) | ((y & 15) << (4+4));
                    return section.getStates().get(index).getFluidState();
                }

                return AIR_FLUIDSTATE;
            }
            // Paper end - get block chunk optimisation
        """);
        source.insert("after ProtoChunk/<init>(ChunkPos, UpgradeData, LevelChunkSection @Nullable [], ProtoChunkTicks<Block>, ProtoChunkTicks<Fluid>, LevelHeightAccessor, PalettedContainerFactory, BlendingData)/use this [2/2]", """
                // Paper start - get block chunk optimisation
                this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(levelHeightAccessor);
                this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(levelHeightAccessor);
                // Paper end - get block chunk optimisation
        """);
        source.insert("before ProtoChunk/getBlockState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos pos) {
                return this.getFluidState(pos);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos pos) {
                return this.getBlockState(pos);
            }
            // Paper end

        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/call getY", "after ProtoChunk/getBlockState(BlockPos)/if", """
                // Paper start
                return this.getBlockState(pos.getX(), pos.getY(), pos.getZ());
            }
        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/call getSection", "after ProtoChunk/getBlockState(BlockPos)/call getX", """
            public BlockState getBlockState(final int x, final int y, final int z) {
                // Paper end
                return this.moonrise$getBlock(x, y, z); // Paper - get block chunk optimisation
        """);
        source.replace("before ProtoChunk/getFluidState(BlockPos)/call getY", "after ProtoChunk/getFluidState(BlockPos)/call getX", """
                return this.moonrise$getFluid(pos.getX(), pos.getY(), pos.getZ()); // Paper - get block chunk optimisation
        """);
        source.replace("ProtoChunk/setBlockState(BlockPos, BlockState, int)/access skyLightSources", "                // Paper - rewrite chunk system\n");
        if (source.version().equals("26.4.1")) {
            source.insert("after ProtoChunk/setRetroGen(RetroGen)/use this", """
                    // Paper start
                    if (retroGen != null && retroGen.targetStatus() == ChunkStatus.FULL) {
                        this.upgradedFullChunk = true;
                    }
                    // Paper end
            """);
        }
    }
}
