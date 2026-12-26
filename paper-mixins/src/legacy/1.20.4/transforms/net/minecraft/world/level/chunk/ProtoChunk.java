package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        //? if >= 1.21.3 {
        source.replace("ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/access skyLightSources", """
                                // Paper - rewrite chunk system
        """);
        //?} else if >= 1.21.1 {
        /*source.replace("after ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/call hasDifferentLightProperties", "before ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/call checkBlock", """
                                // Paper - rewrite chunk system
        """);
        *///?} else {
        /*source.replace("after ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/call hasDifferentLightProperties", "before ProtoChunk/setBlockState(BlockPos, BlockState, boolean)/call checkBlock", """
                                // Paper - starlight - remove skyLightSources
        """);
        *///?}
    }
}
