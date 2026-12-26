package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ProtoChunk/<init>(ChunkPos, UpgradeData, LevelChunkSection[], ProtoChunkTicks<Block>, ProtoChunkTicks<Fluid>, LevelHeightAccessor, Registry<Biome>, BlendingData)/call super", """
                // Paper start - rewrite light engine
                if (!(this instanceof ImposterProtoChunk)) {
                    this.setBlockNibbles(ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(world));
                    this.setSkyNibbles(ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(world));
                }
                // Paper end - rewrite light engine
        """);
        source.insert("before ProtoChunk/getBlockState(BlockPos)", """
            // Paper start - If loaded util
            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                return this.getFluidState(blockposition);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                return this.getBlockState(blockposition);
            }
            // Paper end

        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/i", "after ProtoChunk/getBlockState(BlockPos)/parenthesized", """
                // Paper start
                return getBlockState(pos.getX(), pos.getY(), pos.getZ());
            }
            public BlockState getBlockState(final int x, final int y, final int z) {
                if (this.isOutsideBuildHeight(y)) {
        """);
        source.replace("before ProtoChunk/getBlockState(BlockPos)/call getSection", "after ProtoChunk/getBlockState(BlockPos)/and", """
                    LevelChunkSection levelChunkSection = this.getSections()[this.getSectionIndex(y)];
                    return levelChunkSection.hasOnlyAir() ? Blocks.AIR.defaultBlockState() : levelChunkSection.getBlockState(x & 15, y & 15, z & 15);
        """);
        source.insert("after ProtoChunk/getBlockState(BlockPos)", """
            // Paper end
        """);
    }
}
