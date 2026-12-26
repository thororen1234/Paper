package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDrowned implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityDrowned/m()/member_reference", "before EntityDrowned/m()/use EntityIronGolem", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget<>(this, EntityVillagerAbstract.class, false)); // Paper
        """);
    }
}
