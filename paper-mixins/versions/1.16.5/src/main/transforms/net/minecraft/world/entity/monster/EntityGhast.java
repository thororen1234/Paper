package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGhast implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityGhast/PathfinderGoalGhastAttackTarget/e()/call getPower", """
                            // CraftBukkit - set bukkitYield when setting explosionpower
                            entitylargefireball.bukkitYield = entitylargefireball.yield = this.ghast.getPower();
        """);
    }
}
