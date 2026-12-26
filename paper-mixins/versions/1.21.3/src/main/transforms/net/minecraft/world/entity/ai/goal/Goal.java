package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Goal", "after Goal/flags", """
            private final EnumSet<Goal.Flag> flags = EnumSet.noneOf(Goal.Flag.class); // Paper unused, but dummy to prevent plugins from crashing as hard. Theyll need to support paper in a special case if this is super important, but really doesn't seem like it would be.
            private final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from pathfindergoalselector

            // Paper start - remove streams from pathfindergoalselector; make sure types are not empty
            public Goal() {
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
                }
            }
            // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("head Goal/setFlags(EnumSet<Goal.Flag>)", "tail Goal/setFlags(EnumSet<Goal.Flag>)", """
                // Paper start - remove streams from pathfindergoalselector
                this.goalTypes.clear();
                this.goalTypes.addAllUnchecked(controls);
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("before Goal/getFlags()", "tail Goal/getFlags()", """
            // Paper start - remove streams from pathfindergoalselector
            public ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> getFlags() {
                return this.goalTypes;
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.insert("before Goal/Flag", """
            // Paper start - Mob goal api
            private com.destroystokyo.paper.entity.ai.PaperVanillaGoal<?> vanillaGoal;
            public <T extends org.bukkit.entity.Mob> com.destroystokyo.paper.entity.ai.Goal<T> asPaperVanillaGoal() {
                if(this.vanillaGoal == null) {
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
