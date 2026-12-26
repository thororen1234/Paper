package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Drowned implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Drowned/addBehaviourGoals()/use AbstractVillager", """
                    if (this.level().spigotConfig.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Paper - Check drowned for villager aggression config
            """);
        } else {
            source.replace("Drowned/addBehaviourGoals()/use AbstractVillager", """
                    if (this.level().paperConfig().entities.behavior.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Paper - Check drowned for villager aggression config
            """);
        }
    }
}
