package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ImposterProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ImposterProtoChunk/use ProtoChunk", """
        public class ImposterProtoChunk extends ProtoChunk implements ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk { // Paper - rewrite chunk system
        """);
        source.insert("before ImposterProtoChunk/getBlockEntity(BlockPos)", """
            // Paper start - rewrite chunk system
            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getBlockNibbles() {
                return ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$getBlockNibbles();
            }

            @Override
            public void starlight$setBlockNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$setBlockNibbles(nibbles);
            }

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getSkyNibbles() {
                return ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$getSkyNibbles();
            }

            @Override
            public void starlight$setSkyNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$setSkyNibbles(nibbles);
            }

            @Override
            public boolean[] starlight$getSkyEmptinessMap() {
                return ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$getSkyEmptinessMap();
            }

            @Override
            public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
                ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$setSkyEmptinessMap(emptinessMap);
            }

            @Override
            public boolean[] starlight$getBlockEmptinessMap() {
                return ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$getBlockEmptinessMap();
            }

            @Override
            public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
                ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)this.wrapped).starlight$setBlockEmptinessMap(emptinessMap);
            }
            // Paper end - rewrite chunk system

            // Paper start - get block chunk optimisation
            @Override
            public BlockState moonrise$getBlock(final int x, final int y, final int z) {
                return this.wrapped.moonrise$getBlock(x, y, z);
            }

            @Override
            public FluidState moonrise$getFluid(final int x, final int y, final int z) {
                return this.wrapped.moonrise$getFluid(x, y, z);
            }
            // Paper end - get block chunk optimisation

        """);
        source.insert("before ImposterProtoChunk/getFluidState(BlockPos)", """
            // Paper start
            @Override
            public final BlockState getBlockState(final int x, final int y, final int z) {
                return this.wrapped.getBlockStateFinal(x, y, z);
            }
            // Paper end

        """);
    }
}
