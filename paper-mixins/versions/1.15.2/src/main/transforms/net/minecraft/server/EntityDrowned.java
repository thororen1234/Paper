package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDrowned implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityDrowned/l()/member_reference", "before EntityDrowned/l()/use EntityIronGolem", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillagerAbstract.class, false)); // Paper
        """);
    }
}
