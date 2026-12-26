package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombifiedPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "after ZombifiedPiglin/ZOMBIFIED_PIGLIN_BABY_EYE_HEIGHT_ADJUSTMENT",
            //?} else {
            /*"after ZombifiedPiglin/ticksUntilNextAlert",
            *///?}
            """
            private HurtByTargetGoal pathfinderGoalHurtByTarget; // Paper
        """);
        source.replace("ZombifiedPiglin/addBehaviourGoals()/new_array",
        //? if >= 1.18.2 {
            """
                this.targetSelector.addGoal(1, pathfinderGoalHurtByTarget = (new HurtByTargetGoal(this, new Class[0])).setAlertOthers()); // Paper - assign field
        """);
        //?} else {
        /*    """
                this.targetSelector.addGoal(1, pathfinderGoalHurtByTarget = new HurtByTargetGoal(this).setAlertOthers(new Class[0])); // CraftBukkit - decompile error // Paper - assign field
        """);
        *///?}
        source.insert("before ZombifiedPiglin/startPersistentAngerTimer()/return", """
                    pathfinderGoalHurtByTarget.stop(); // Paper - clear goalTargets to fix cancellation
        """);
    }
}
