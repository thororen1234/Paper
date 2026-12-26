package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Goal", "after Goal/flags", """
            private final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from GoalSelector

            // Paper start - remove streams from GoalSelector; make sure types are not empty
            protected Goal() {
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
                }
            }
            // Paper end - remove streams from GoalSelector
        """);
        source.replace("head Goal/setFlags(EnumSet<Goal.Flag>)", "tail Goal/setFlags(EnumSet<Goal.Flag>)", """
                // Paper start - remove streams from GoalSelector
                this.goalTypes.clear();
                this.goalTypes.addAllUnchecked(flagSet);
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
                }
                // Paper end - remove streams from GoalSelector
        """);
        source.replace("before Goal/getFlags()", "tail Goal/getFlags()", """
            // Paper start - remove streams from GoalSelector
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
                return this.goalTypes;
                // Paper end - remove streams from GoalSelector
            }


            // Paper start - Mob Goal API
            public boolean hasFlag(final Goal.Flag flag) {
                return this.goalTypes.hasElement(flag);
        """);
        source.insert("before Goal/adjustedTickDelay(int)", """
            public void addFlag(final Goal.Flag flag) {
                this.goalTypes.addUnchecked(flag);
            }
            // Paper end - Mob Goal API

        """);
        source.insert("before Goal/Flag", """
            // Paper start - Mob goal api
            private com.destroystokyo.paper.entity.ai.PaperVanillaGoal<?> vanillaGoal;
            public <T extends org.bukkit.entity.Mob> com.destroystokyo.paper.entity.ai.Goal<T> asPaperVanillaGoal() {
                if (this.vanillaGoal == null) {
                    this.vanillaGoal = new com.destroystokyo.paper.entity.ai.PaperVanillaGoal<>(this);
                }
                //noinspection unchecked
                return (com.destroystokyo.paper.entity.ai.Goal<T>) this.vanillaGoal;
            }
            // Paper end - Mob goal api

        """);
        source.insert("head Goal/Flag", """
                UNKNOWN_BEHAVIOR, // Paper - add UNKNOWN_BEHAVIOR
        """);
    }
}
