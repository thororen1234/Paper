package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MagmaBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MagmaBlock/stepOn(Level, BlockPos, BlockState, Entity)/call hurt", """
                    entity.hurt(level.damageSources().hotFloor().eventBlockDamager(level, pos), 1.0F); // CraftBukkit
        """);
    }
}
