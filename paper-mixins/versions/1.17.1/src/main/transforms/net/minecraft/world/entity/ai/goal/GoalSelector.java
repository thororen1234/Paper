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
            private static final Goal.Flag[] PATHFINDER_GOAL_TYPES = Goal.Flag.values(); // Paper - remove streams from pathfindergoalselector
        """);
        source.insert("before GoalSelector/removeGoal(Goal)", """
            // Paper start
            public boolean inactiveTick() {
                this.curRate++;
                return this.curRate % this.newGoalRate == 0;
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
        source.replace("head GoalSelector/removeGoal(Goal)", "tail GoalSelector/removeGoal(Goal)", """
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
        """);
        source.replace("before GoalSelector/tick()/block [2/10]", "before GoalSelector/tick()/if", """
                // Paper start - remove streams from pathfindergoalselector
                for (java.util.Iterator<WrappedGoal> iterator = this.availableGoals.iterator(); iterator.hasNext();) {
                    WrappedGoal wrappedGoal = iterator.next();
        """);
        source.replace("GoalSelector/tick()/call remove", """
                        continue;
                    }
                    if (!this.goalTypes.hasCommonElements(wrappedGoal.getFlags()) && wrappedGoal.canContinueToUse()) {
                        continue;
                    }
                    wrappedGoal.stop();
                }
                // Paper end - remove streams from pathfindergoalselector
                this.lockedFlags.forEach((pathfindergoal_type, pathfindergoalwrapped) -> {
                    if (!pathfindergoalwrapped.isRunning()) {
                        this.lockedFlags.remove(pathfindergoal_type);
        """);
        source.replace("before GoalSelector/tick()/access availableGoals", "before GoalSelector/tick()/call start", """

                // Paper start - remove streams from pathfindergoalselector
                goal_update_loop: for (java.util.Iterator<WrappedGoal> iterator = this.availableGoals.iterator(); iterator.hasNext();) {
                    WrappedGoal wrappedGoal = iterator.next();
                    if (wrappedGoal.isRunning()) {
                        continue;
                    }

                    com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<net.minecraft.world.entity.ai.goal.Goal.Flag> wrappedGoalSet = wrappedGoal.getFlags();

                    if (this.goalTypes.hasCommonElements(wrappedGoalSet)) {
                        continue;
                    }

                    long iterator1 = wrappedGoalSet.getBackingSet();
                    int wrappedGoalSize = wrappedGoalSet.size();
                    for (int i = 0; i < wrappedGoalSize; ++i) {
                        Goal.Flag type = PATHFINDER_GOAL_TYPES[Long.numberOfTrailingZeros(iterator1)];
                        iterator1 ^= io.papermc.paper.util.IntegerUtil.getTrailingBit(iterator1);
                        WrappedGoal wrapped = this.lockedFlags.getOrDefault(type, GoalSelector.NO_GOAL);
                        if (!wrapped.canBeReplacedBy(wrappedGoal)) {
                            continue goal_update_loop;
                        }
                    }

                    if (!wrappedGoal.canUse()) {
                        continue;
                    }

                    iterator1 = wrappedGoalSet.getBackingSet();
                    wrappedGoalSize = wrappedGoalSet.size();
                    for (int i = 0; i < wrappedGoalSize; ++i) {
                        Goal.Flag type = PATHFINDER_GOAL_TYPES[Long.numberOfTrailingZeros(iterator1)];
                        iterator1 ^= io.papermc.paper.util.IntegerUtil.getTrailingBit(iterator1);
                        WrappedGoal wrapped = this.lockedFlags.getOrDefault(type, GoalSelector.NO_GOAL);

                        wrapped.stop();
                        this.lockedFlags.put(type, wrappedGoal);
                    }
        """);
        source.replace("after GoalSelector/tick()/call start", "after GoalSelector/tick()/block [9/10]", """
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("after GoalSelector/tick()/call push [3/3]", "before GoalSelector/tick()/call pop [3/3]", """
                // Paper start - remove streams from pathfindergoalselector
                for (java.util.Iterator<WrappedGoal> iterator = this.availableGoals.iterator(); iterator.hasNext();) {
                    WrappedGoal wrappedGoal = iterator.next();
                    if (wrappedGoal.isRunning()) {
                        wrappedGoal.tick();
                    }
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("head GoalSelector/disableControlFlag(Goal.Flag)", "tail GoalSelector/disableControlFlag(Goal.Flag)", """
                this.goalTypes.addUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("head GoalSelector/enableControlFlag(Goal.Flag)", "tail GoalSelector/enableControlFlag(Goal.Flag)", """
                this.goalTypes.removeUnchecked(control); // Paper - remove streams from pathfindergoalselector
        """);
    }
}
