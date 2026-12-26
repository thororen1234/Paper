package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Goal/call noneOf", """
            private final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from GoalSelector
        """);
        source.replace("before Goal/setFlags(EnumSet<Goal.Flag>)/call clear", "after Goal/setFlags(EnumSet<Goal.Flag>)/call addAll", """
                // Paper start - remove streams from GoalSelector
                this.goalTypes.clear();
                this.goalTypes.addAllUnchecked(requiredControlFlags);
                // Paper end - remove streams from GoalSelector
        """);
        source.replace("before Goal/getFlags()", "after Goal/getFlags()/use this", """
            // Paper start - remove streams from GoalSelector
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
                return this.goalTypes;
                // Paper end - remove streams from GoalSelector
        """);
        source.insert("before Goal/adjustedTickDelay(int)", """

            // Paper start - Mob Goal API
            public boolean hasFlag(final Goal.Flag flag) {
                return this.goalTypes.hasElement(flag); // Paper - remove streams from GoalSelector
            }

            public void addFlag(final Goal.Flag flag) {
                this.goalTypes.addUnchecked(flag); // Paper - remove streams from GoalSelector
            }
            // Paper end - Mob Goal API

        """);
        source.insert("before Goal/Flag", """
            // Paper start - Mob goal api
            private com.destroystokyo.paper.entity.ai.PaperGoal<?> paperGoal;
            public <T extends org.bukkit.entity.Mob> com.destroystokyo.paper.entity.ai.Goal<T> asPaperGoal() {
                if (this.paperGoal == null) {
                    this.paperGoal = new com.destroystokyo.paper.entity.ai.PaperGoal<>(this);
                }
                //noinspection unchecked
                return (com.destroystokyo.paper.entity.ai.Goal<T>) this.paperGoal;
            }
            // Paper end - Mob goal api

        """);
    }
}
