package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Drowned implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Drowned/addBehaviourGoals()/use AbstractVillager",
        //? if >= 1.21.4 {
            """
                if (this.level().spigotConfig.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false)); // Paper - Check drowned for villager aggression config
        """);
        //?} else {
        /*    """
                if (this.level().spigotConfig.zombieAggressiveTowardsVillager) this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));  // Paper - Check drowned for villager aggression config
        """);
        *///?}
    }
}
