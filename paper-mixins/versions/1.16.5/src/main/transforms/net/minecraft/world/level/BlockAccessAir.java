package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockAccessAir implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockAccessAir/getType(BlockPosition)", """
            // Paper start - If loaded util
            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                return this.getFluid(blockposition);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                return this.getType(blockposition);
            }
            // Paper end

        """);
    }
}
