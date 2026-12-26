package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GoalSelector/profiler", "after GoalSelector/call noneOf", """
            private static final Goal.Flag[] GOAL_FLAG_VALUES = Goal.Flag.values(); // Paper - remove streams from pathfindergoalselector
            private final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from pathfindergoalselector
            private int curRate;
        """);
        source.insert("before GoalSelector/removeGoal(Goal)", """
            // Paper start
            public boolean inactiveTick() {
                this.curRate++;
                return this.curRate % 3 == 0; // TODO newGoalRate was already unused in 1.20.4, check if this is correct
            }
            public boolean hasTasks() {
                for (WrappedGoal task : this.availableGoals) {
                    if (task.isRunning()) {
                        return true;
                    }
                }
                return false;
            }
            // Paper end
        """);
        source.replace("before GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", "tail GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", """
            // Paper start
            private static boolean goalContainsAnyFlags(WrappedGoal goal, ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> controls) {
                return goal.getFlags().hasCommonElements(controls);
        """);
        source.replace("head GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)", "before GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)/if", """
                long flagIterator = goal.getFlags().getBackingSet();
                int wrappedGoalSize = goal.getFlags().size();
                for (int i = 0; i < wrappedGoalSize; ++i) {
                    final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                    flagIterator ^= ca.spottedleaf.concurrentutil.util.IntegerUtil.getTrailingBit(flagIterator);
                    // Paper end
        """);
        source.replace("after GoalSelector/tick()/wrappedGoal", "after GoalSelector/tick()/conditional_or", """
                    if (wrappedGoal.isRunning() && (goalContainsAnyFlags(wrappedGoal, this.goalTypes) || !wrappedGoal.canContinueToUse())) { // Paper - Perf: optimize goal types by removing streams
        """);
        source.replace("after GoalSelector/tick()/wrappedGoal2", "after GoalSelector/tick()/flag", """
                    // Paper start
                    if (!wrappedGoal2.isRunning() && !goalContainsAnyFlags(wrappedGoal2, this.goalTypes) && goalCanBeReplacedForAllFlags(wrappedGoal2, this.lockedFlags) && wrappedGoal2.canUse()) {
                        long flagIterator = wrappedGoal2.getFlags().getBackingSet();
                        int wrappedGoalSize = wrappedGoal2.getFlags().size();
                        for (int i = 0; i < wrappedGoalSize; ++i) {
                            final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                            flagIterator ^= ca.spottedleaf.concurrentutil.util.IntegerUtil.getTrailingBit(flagIterator);
                            // Paper end
        """);
        source.replace("head GoalSelector/disableControlFlag(Goal.Flag)", "tail GoalSelector/disableControlFlag(Goal.Flag)", """
                this.goalTypes.addUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("head GoalSelector/enableControlFlag(Goal.Flag)", "tail GoalSelector/enableControlFlag(Goal.Flag)", """
                this.goalTypes.removeUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
    }
}
