package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyLevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before EmptyLevelChunk", "after EmptyLevelChunk/use LevelChunk",
            //?} else {
            /*"before EmptyLevelChunk", "head EmptyLevelChunk",
            *///?}
            """
        public class EmptyLevelChunk extends LevelChunk implements ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk { // Paper - rewrite chunk system
        """);
        source.insert("before EmptyLevelChunk/getBlockState(BlockPos)", """
            // Paper start - rewrite chunk system
            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getBlockNibbles() {
                return ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(this.getLevel());
            }

            @Override
            public void starlight$setBlockNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {}

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getSkyNibbles() {
                return ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(this.getLevel());
            }

            @Override
            public void starlight$setSkyNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {}

            @Override
            public boolean[] starlight$getSkyEmptinessMap() {
                return null;
            }

            @Override
            public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {}

            @Override
            public boolean[] starlight$getBlockEmptinessMap() {
                return null;
            }

            @Override
            public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {}
            // Paper end - rewrite chunk system

        """);
        source.insert("after EmptyLevelChunk/getBlockState(BlockPos)", """
            // Paper start
            @Override
            public BlockState getBlockState(final int x, final int y, final int z) {
                return Blocks.VOID_AIR.defaultBlockState();
            }
            // Paper end
        """);
    }
}
