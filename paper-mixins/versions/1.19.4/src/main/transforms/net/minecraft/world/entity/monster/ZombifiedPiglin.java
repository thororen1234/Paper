package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombifiedPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ZombifiedPiglin/ZOMBIFIED_PIGLIN_BABY_EYE_HEIGHT_ADJUSTMENT", """
            private HurtByTargetGoal pathfinderGoalHurtByTarget; // Paper
        """);
        source.replace("ZombifiedPiglin/addBehaviourGoals()/new_array", """
                this.targetSelector.addGoal(1, pathfinderGoalHurtByTarget = (new HurtByTargetGoal(this, new Class[0])).setAlertOthers()); // Paper - assign field
        """);
        source.insert("before ZombifiedPiglin/startPersistentAngerTimer()/return", """
                    pathfinderGoalHurtByTarget.stop(); // Paper - clear goalTargets to fix cancellation
        """);
    }
}
