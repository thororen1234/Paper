package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Guardian implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Guardian/randomStrollGoal", """
            public Guardian.GuardianAttackGoal guardianAttackGoal; // CraftBukkit - add field
        """);
        source.replace("Guardian/registerGoals()/access GuardianAttackGoal", """
                this.goalSelector.addGoal(4, this.guardianAttackGoal = new Guardian.GuardianAttackGoal(this)); // CraftBukkit - assign field
        """);
    }
}
