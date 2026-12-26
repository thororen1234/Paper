package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Pillager/registerGoals()/access HoldGroundAttackGoal", """
                this.goalSelector.addGoal(2, new Raider.HoldGroundAttackGoal(this, 10.0F)); // Paper - decomp fix
        """);
    }
}
