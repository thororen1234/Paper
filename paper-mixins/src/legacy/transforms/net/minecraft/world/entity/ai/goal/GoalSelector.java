package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GoalSelector/profiler", "before GoalSelector/tickCount", """
            private final EnumSet<Goal.Flag> disabledFlags = EnumSet.noneOf(Goal.Flag.class); // Paper unused, but dummy to prevent plugins from crashing as hard. Theyll need to support paper in a special case if this is super important, but really doesn't seem like it would be.
            private final com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from pathfindergoalselector
        """);
        source.insert("after GoalSelector/newGoalRate", """
            private int curRate;
            private static final Goal.Flag[] GOAL_FLAG_VALUES = Goal.Flag.values(); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("before GoalSelector/removeGoal(Goal)", "tail GoalSelector/removeGoal(Goal)", """
            // Paper start
            public boolean inactiveTick() {
                this.curRate++;
                return this.curRate % this.newGoalRate == 0;
        """);
        source.replace("after GoalSelector/removeGoal(Goal)", "after GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/parenthesized", """
            public boolean hasTasks() {
                for (WrappedGoal task : this.availableGoals) {
                    if (task.isRunning()) {
        """);
        source.insert("after GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/enhanced_for_loop", """
                return false;
            }
            // Paper end
            public void removeGoal(Goal goal) {
                // Paper start - remove streams from pathfindergoalselector
                for (java.util.Iterator<WrappedGoal> iterator = this.availableGoals.iterator(); iterator.hasNext();) {
                    WrappedGoal goalWrapped = iterator.next();
                    if (goalWrapped.getGoal() != goal) {
                        continue;
                    }
                    if (goalWrapped.isRunning()) {
                        goalWrapped.stop();
                    }
                    iterator.remove();
                }
                // Paper end - remove streams from pathfindergoalselector
            }
        """);
        source.replace("before GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/return [2/2]", "tail GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", """
            private static boolean goalContainsAnyFlags(WrappedGoal goal, com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<Goal.Flag> controls) {
                return goal.getFlags().hasCommonElements(controls); // Paper
        """);
        source.replace("head GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)", "before GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)/if", """
                // Paper start
                long flagIterator = goal.getFlags().getBackingSet();
                int wrappedGoalSize = goal.getFlags().size();
                for (int i = 0; i < wrappedGoalSize; ++i) {
                    final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                    flagIterator ^= io.papermc.paper.util.IntegerUtil.getTrailingBit(flagIterator);
                    // Paper end
        """);
        source.replace("after GoalSelector/tick()/wrappedGoal", "after GoalSelector/tick()/conditional_or",
        //? if >= 1.20.4 {
            """
                    if (wrappedGoal.isRunning() && (goalContainsAnyFlags(wrappedGoal, this.goalTypes) || !wrappedGoal.canContinueToUse())) { // Paper - Perf: optimize goal types by removing streams
        """);
        //?} else {
        /*    """
                    if (wrappedGoal.isRunning() && (goalContainsAnyFlags(wrappedGoal, this.goalTypes) || !wrappedGoal.canContinueToUse())) {
        """);
        *///?}
        source.replace("after GoalSelector/tick()/wrappedGoal2", "after GoalSelector/tick()/flag", """
                    // Paper start
                    if (!wrappedGoal2.isRunning() && !goalContainsAnyFlags(wrappedGoal2, this.goalTypes) && goalCanBeReplacedForAllFlags(wrappedGoal2, this.lockedFlags) && wrappedGoal2.canUse()) {
                        long flagIterator = wrappedGoal2.getFlags().getBackingSet();
                        int wrappedGoalSize = wrappedGoal2.getFlags().size();
                        for (int i = 0; i < wrappedGoalSize; ++i) {
                            final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                            flagIterator ^= io.papermc.paper.util.IntegerUtil.getTrailingBit(flagIterator);
                            // Paper end
        """);
        source.replace("head GoalSelector/disableControlFlag(Goal.Flag)", "tail GoalSelector/disableControlFlag(Goal.Flag)",
        //? if >= 1.20.4 {
            """
                this.goalTypes.add(control); // Paper - remove streams from pathfindergoalselector
        """);
        //?} else {
        /*    """
                this.goalTypes.addUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
        *///?}
        source.replace("head GoalSelector/enableControlFlag(Goal.Flag)", "tail GoalSelector/enableControlFlag(Goal.Flag)",
        //? if >= 1.20.4 {
            """
                this.goalTypes.remove(control); // Paper - remove streams from pathfindergoalselector
        """);
        //?} else {
        /*    """
                this.goalTypes.removeUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
        *///?}
    }
}
