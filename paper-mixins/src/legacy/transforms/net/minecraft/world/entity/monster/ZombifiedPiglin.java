package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombifiedPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ZombifiedPiglin/ticksUntilNextAlert", """
            private HurtByTargetGoal pathfinderGoalHurtByTarget; // Paper - fix PigZombieAngerEvent cancellation
        """);
        source.replace("ZombifiedPiglin/addBehaviourGoals()/new_array", """
                this.targetSelector.addGoal(1, pathfinderGoalHurtByTarget = (new HurtByTargetGoal(this, new Class[0])).setAlertOthers()); // Paper - fix PigZombieAngerEvent cancellation
        """);
        source.insert("before ZombifiedPiglin/startPersistentAngerTimer()/return", """
                    pathfinderGoalHurtByTarget.stop(); // Paper - fix PigZombieAngerEvent cancellation
        """);
    }
}
