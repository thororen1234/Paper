package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClipContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ClipContext/fluid", "    public final ClipContext.Fluid fluid; // Paper - optimise collisions - public\n");
        source.replace("ClipContext/<init>(Vec3, Vec3, ClipContext.Block, ClipContext.Fluid, Entity)/call of", """
                this(from, to, block, fluid, (entity == null) ? CollisionContext.empty() : CollisionContext.of(entity)); // CraftBukkit
        """);
    }
}
