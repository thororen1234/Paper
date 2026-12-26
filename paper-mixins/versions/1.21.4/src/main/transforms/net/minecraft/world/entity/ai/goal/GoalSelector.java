package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GoalSelector/call noneOf", """
            private static final Goal.Flag[] GOAL_FLAG_VALUES = Goal.Flag.values(); // Paper - remove streams from GoalSelector
            private final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> goalTypes = new ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<>(Goal.Flag.class); // Paper - remove streams from GoalSelector
            private int curRate; // Paper - EAR 2
        """);
        source.insert("before GoalSelector/removeGoal(Goal)", """
            // Paper start - EAR 2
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
            // Paper end - EAR 2

        """);
        source.replace("before GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", "tail GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", """
            // Paper start - Perf: optimize goal types
            private static boolean goalContainsAnyFlags(WrappedGoal goal, ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> flags) {
                return goal.getFlags().hasCommonElements(flags);
        """);
        source.replace("head GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)", "after GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)/flag1", """
                long flagIterator = goal.getFlags().getBackingSet();
                int wrappedGoalSize = goal.getFlags().size();
                for (int i = 0; i < wrappedGoalSize; ++i) {
                    final Goal.Flag flag1 = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                    flagIterator ^= ca.spottedleaf.concurrentutil.util.IntegerUtil.getTrailingBit(flagIterator);
                    // Paper end - Perf: optimize goal types
        """);
        source.replace("GoalSelector/tick()/conditional_or", """
                    if (wrappedGoal.isRunning() && (goalContainsAnyFlags(wrappedGoal, this.goalTypes) || !wrappedGoal.canContinueToUse())) { // Paper - Perf: optimize goal types by removing streams
        """);
        source.replace("after GoalSelector/tick()/wrappedGoalx", "after GoalSelector/tick()/flag", """
                    // Paper start
                    if (!wrappedGoalx.isRunning() && !goalContainsAnyFlags(wrappedGoalx, this.goalTypes) && goalCanBeReplacedForAllFlags(wrappedGoalx, this.lockedFlags) && wrappedGoalx.canUse()) {
                        long flagIterator = wrappedGoalx.getFlags().getBackingSet();
                        int wrappedGoalSize = wrappedGoalx.getFlags().size();
                        for (int i = 0; i < wrappedGoalSize; ++i) {
                            final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                            flagIterator ^= ca.spottedleaf.concurrentutil.util.IntegerUtil.getTrailingBit(flagIterator);
                            // Paper end
        """);
        source.replace("head GoalSelector/disableControlFlag(Goal.Flag)", "tail GoalSelector/disableControlFlag(Goal.Flag)", """
                this.goalTypes.addUnchecked(flag); // Paper - remove streams from GoalSelector
        """);
        source.replace("head GoalSelector/enableControlFlag(Goal.Flag)", "tail GoalSelector/enableControlFlag(Goal.Flag)", """
                this.goalTypes.removeUnchecked(flag); // Paper - remove streams from GoalSelector
        """);
    }
}
