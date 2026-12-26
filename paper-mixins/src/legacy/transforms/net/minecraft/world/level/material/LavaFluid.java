package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LavaFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head LavaFluid/getExplosionResistance()/block", "tail LavaFluid/getExplosionResistance()", """
                return Blocks.LAVA.getExplosionResistance(); // Paper - Get explosion resistance from actual block
        """);
    }
}
