package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Guardian implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Guardian/randomStrollGoal", "    public @Nullable GuardianAttackGoal guardianAttackGoal; // CraftBukkit - add field\n");
        source.replace("Guardian/registerGoals()/new Guardian.GuardianAttackGoal", """
                this.goalSelector.addGoal(4, this.guardianAttackGoal = new Guardian.GuardianAttackGoal(this)); // CraftBukkit - assign field
        """);
    }
}
