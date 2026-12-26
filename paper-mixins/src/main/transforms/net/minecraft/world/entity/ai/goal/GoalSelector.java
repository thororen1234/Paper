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
        source.replace("before GoalSelector/removeGoal(Goal)", "after GoalSelector/removeGoal(Goal)/call removeAllGoals", """
            // Paper start - EAR 2
            public boolean inactiveTick() {
                this.curRate++;
                return this.curRate % 3 == 0; // TODO newGoalRate was already unused in 1.20.4, check if this is correct
        """);
        source.replace("before GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", "after GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/call contains", """
            public boolean hasTasks() {
                for (final WrappedGoal task : this.availableGoals) {
                    if (task.isRunning()) {
        """);
        source.replace("after GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/enhanced_for_loop", "before GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)/return [2/2]", "");
        source.insert("after GoalSelector/goalContainsAnyFlags(WrappedGoal, EnumSet<Goal.Flag>)", """
            // Paper end - EAR 2

            public void removeGoal(final Goal toRemove) {
                this.removeAllGoals(goal -> goal == toRemove);
            }

            // Paper start - Perf: optimize goal types
            private static boolean goalContainsAnyFlags(final WrappedGoal goal, final ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet<Goal.Flag> disabledFlags) {
                return goal.getFlags().hasCommonElements(disabledFlags);
            }
        """);
        source.replace("GoalSelector/goalCanBeReplacedForAllFlags(WrappedGoal, Map<Goal.Flag, WrappedGoal>)/call getFlags", """
                long flagIterator = goal.getFlags().getBackingSet();
                final int flagSize = goal.getFlags().size();
                for (int i = 0; i < flagSize; ++i) {
                    final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                    flagIterator ^= ca.spottedleaf.common.util.IntegerUtil.getTrailingBit(flagIterator);
                    // Paper end - Perf: optimize goal types
        """);
        source.replace("GoalSelector/tick()/call canContinueToUse", """
                    if (goal.isRunning() && (goalContainsAnyFlags(goal, this.goalTypes) || !goal.canContinueToUse())) { // Paper - Perf: optimize goal types by removing streams
        """);
        source.replace("before GoalSelector/tick()/call canUse", "after GoalSelector/tick()/call getFlags", """
                    // Paper start
                    if (!goal.isRunning() && !goalContainsAnyFlags(goal, this.goalTypes) && goalCanBeReplacedForAllFlags(goal, this.lockedFlags) && goal.canUse()) {
                        long flagIterator = goal.getFlags().getBackingSet();
                        int wrappedGoalSize = goal.getFlags().size();
                        for (int i = 0; i < wrappedGoalSize; ++i) {
                            final Goal.Flag flag = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
                            flagIterator ^= ca.spottedleaf.common.util.IntegerUtil.getTrailingBit(flagIterator);
                            // Paper end
        """);
        source.replace("GoalSelector/disableControlFlag(Goal.Flag)/call add", """
                this.goalTypes.addUnchecked(flag); // Paper - remove streams from GoalSelector
        """);
        source.replace("GoalSelector/enableControlFlag(Goal.Flag)/call remove", """
                this.goalTypes.removeUnchecked(flag); // Paper - remove streams from GoalSelector
        """);
    }
}
