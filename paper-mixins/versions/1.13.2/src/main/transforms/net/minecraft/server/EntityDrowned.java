package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDrowned implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityDrowned/l()/new EntityDrowned.b", "after EntityDrowned/l()/use EntityVillager", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillager.class, false));
        """);
    }
}
