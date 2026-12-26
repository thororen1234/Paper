package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import ca.spottedleaf.starlight.light.SWMRNibbleArray;
        import ca.spottedleaf.starlight.light.StarLightEngine;
        """);
        source.insert("after ProtoChunk/isLightCorrect", """
            // Paper start - Add level
            final net.minecraft.world.level.Level level;
            @Override
            public net.minecraft.world.level.Level getLevel() {
                return this.level;
            }
            // Paper end
            private static boolean PRINTED_OUTDATED_CTOR_MSG = false; // Paper - Add level
        """);
        source.insert("before ProtoChunk/<init>(ChunkPos, UpgradeData, LevelHeightAccessor)", """
            // Paper start - rewrite light engine
            protected volatile SWMRNibbleArray[] blockNibbles;
            protected volatile SWMRNibbleArray[] skyNibbles;
            protected volatile boolean[] skyEmptinessMap;
            protected volatile boolean[] blockEmptinessMap;

            @Override
            public SWMRNibbleArray[] getBlockNibbles() {
                return this.blockNibbles;
            }

            @Override
            public void setBlockNibbles(SWMRNibbleArray[] nibbles) {
                this.blockNibbles = nibbles;
            }

            @Override
            public SWMRNibbleArray[] getSkyNibbles() {
                return this.skyNibbles;
            }

            @Override
            public void setSkyNibbles(SWMRNibbleArray[] nibbles) {
                this.skyNibbles = nibbles;
            }

            @Override
            public boolean[] getSkyEmptinessMap() {
                return this.skyEmptinessMap;
            }

            @Override
            public void setSkyEmptinessMap(boolean[] emptinessMap) {
                this.skyEmptinessMap = emptinessMap;
            }

            @Override
            public boolean[] getBlockEmptinessMap() {
                return this.blockEmptinessMap;
            }

            @Override
            public void setBlockEmptinessMap(boolean[] emptinessMap) {
                this.blockEmptinessMap = emptinessMap;
            }
            // Paper end - rewrite light engine

            @Deprecated // Paper start - add level
        """);
        source.insert("head ProtoChunk/<init>(ChunkPos, UpgradeData, LevelHeightAccessor)", """
                // Paper start
                this(pos, upgradeData, world, null);
                if (!PRINTED_OUTDATED_CTOR_MSG) {
                    new IllegalArgumentException("Must use ProtoChunk constructor with the ServerLevel parameter").printStackTrace();
                    PRINTED_OUTDATED_CTOR_MSG = true;
                }
            }
            public ProtoChunk(ChunkPos pos, UpgradeData upgradeData, LevelHeightAccessor world, net.minecraft.server.level.ServerLevel level) {
                // Paper end
        """);
        source.replace("after ProtoChunk/<init>(ChunkPos, UpgradeData, LevelHeightAccessor)/use fluid", "tail ProtoChunk/<init>(ChunkPos, UpgradeData, LevelHeightAccessor)", """
                }, pos, world), world, level); // Paper - add level
        """);
        source.insert("before ProtoChunk/<init>(ChunkPos, UpgradeData, LevelChunkSection[], ProtoTickList<Block>, ProtoTickList<Fluid>, LevelHeightAccessor)", """
            @Deprecated // Paper start - add level
        """);
        source.insert("head ProtoChunk/<init>(ChunkPos, UpgradeData, LevelChunkSection[], ProtoTickList<Block>, ProtoTickList<Fluid>, LevelHeightAccessor)", """
                // Paper start
                this(pos, upgradeData, levelChunkSections, blockTickScheduler, fluidTickScheduler, world, null);
                if (!PRINTED_OUTDATED_CTOR_MSG) {
                    new IllegalArgumentException("Must use ProtoChunk constructor with the ServerLevel parameter").printStackTrace();
                    PRINTED_OUTDATED_CTOR_MSG = true;
                }
            }
            public ProtoChunk(ChunkPos pos, UpgradeData upgradeData, @Nullable LevelChunkSection[] levelChunkSections, ProtoTickList<Block> blockTickScheduler, ProtoTickList<Fluid> fluidTickScheduler, LevelHeightAccessor world, net.minecraft.server.level.ServerLevel level) {
                // Paper start
                this.blockNibbles = StarLightEngine.getFilledEmptyLight(world);
                this.skyNibbles = StarLightEngine.getFilledEmptyLight(world);
                // Paper end
                this.level = level;
                // Paper end
        """);
        source.insert("before ProtoChunk/getBlockState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public BlockState getTypeIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end

        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/i", "after ProtoChunk/getBlockState(BlockPos)/parenthesized", """
                // Paper start
                return getType(pos.getX(), pos.getY(), pos.getZ());
            }
            public BlockState getType(final int x, final int y, final int z) {
                if (this.isOutsideBuildHeight(y)) {
        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/array_access", "after ProtoChunk/getBlockState(BlockPos)/and", """
                    LevelChunkSection chunksection = this.getSections()[this.getSectionIndex(y)];
                    return chunksection == LevelChunk.EMPTY_SECTION || chunksection.isEmpty() ? Blocks.AIR.defaultBlockState() : chunksection.getBlockState(x & 15, y & 15, z & 15);
        """);
        source.insert("after ProtoChunk/getBlockState(BlockPos)", """
            // Paper end
        """);
        source.replace("after ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/blockState", "after ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/call isOrAfter", """
                        if (this.status.isOrAfter(ChunkStatus.LIGHT) && state != blockState && (state.getLightBlock(this, pos) != blockState.getLightBlock(this, pos) || state.getLightEmission() != blockState.getLightEmission() || state.useShapeForLightOcclusion() || blockState.useShapeForLightOcclusion())) { // Paper - move block updates to only happen after lighting occurs (or during, thanks chunk system)
        """);
    }
}
