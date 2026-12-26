package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.util.set.OptimizedSmallEnumSet; // Paper - remove streams from pathfindergoalselector
        """);
        source.insert("before access Map", """
        import java.util.Iterator; // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("after PathfinderGoalSelector/c", "after PathfinderGoalSelector/d", """
            private final Set<PathfinderGoalWrapped> d = Sets.newLinkedHashSet();public Set<PathfinderGoalWrapped> getTasks() { return d; }// Paper - OBFHELPER
        """);
        source.replace("after PathfinderGoalSelector/e", "after PathfinderGoalSelector/g", """
            private final EnumSet<PathfinderGoal.Type> f = EnumSet.noneOf(PathfinderGoal.Type.class); // Paper unused, but dummy to prevent plugins from crashing as hard. Theyll need to support paper in a special case if this is super important, but really doesn't seem like it would be.
            private final OptimizedSmallEnumSet<PathfinderGoal.Type> goalTypes = new OptimizedSmallEnumSet<>(PathfinderGoal.Type.class); // Paper - remove streams from pathfindergoalselector
            private int g = 3;private int getTickRate() { return g; } // Paper - OBFHELPER
            private int curRate;private int getCurRate() { return curRate; } private void incRate() { this.curRate++; } // Paper TODO
        """);
        source.replace("before PathfinderGoalSelector/a(int, PathfinderGoal)", "head PathfinderGoalSelector/a(int, PathfinderGoal)", """
            public void addGoal(int priority, PathfinderGoal goal) {a(priority, goal);} public void a(int i, PathfinderGoal pathfindergoal) { // Paper - OBFHELPER
        """);
        source.replace("before PathfinderGoalSelector/a(PathfinderGoal)", "tail PathfinderGoalSelector/a(PathfinderGoal)", """
            // Paper start
            public boolean inactiveTick() {
                if (getCurRate() % getTickRate() != 0) {
                    incRate();
                    return false;
                } else {
                    return true;
                }
        """);
        source.insert("after PathfinderGoalSelector/a(PathfinderGoal)", """
            public boolean hasTasks() {
                for (PathfinderGoalWrapped task : getTasks()) {
                    if (task.isRunning()) {
                        return true;
                    }
                }
                return false;
            }
            // Paper end

            public void removeGoal(PathfinderGoal goal) {a(goal);} public void a(PathfinderGoal pathfindergoal) { // Paper - OBFHELPER
                // Paper start - remove streams from pathfindergoalselector
                for (Iterator<PathfinderGoalWrapped> iterator = this.d.iterator(); iterator.hasNext();) {
                    PathfinderGoalWrapped goalWrapped = iterator.next();
                    if (goalWrapped.j() != pathfindergoal) {
                        continue;
                    }
                    if (goalWrapped.g()) {
                        goalWrapped.d();
                    }
                    iterator.remove();
                }
                // Paper end - remove streams from pathfindergoalselector
            }

            private static final PathfinderGoal.Type[] PATHFINDER_GOAL_TYPES = PathfinderGoal.Type.values(); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("before PathfinderGoalSelector/doTick()/block [2/12]", "after PathfinderGoalSelector/doTick()/if [2/3]", """
                // Paper start - remove streams from pathfindergoalselector
                for (Iterator<PathfinderGoalWrapped> iterator = this.d.iterator(); iterator.hasNext();) {
                    PathfinderGoalWrapped wrappedGoal = iterator.next();
                    if (!wrappedGoal.g()) {
                        continue;
        """);
        source.replace("after PathfinderGoalSelector/doTick()/if [1/3]", "after PathfinderGoalSelector/doTick()/use PathfinderGoal", """
                    if (!this.goalTypes.hasCommonElements(wrappedGoal.getGoalTypes()) && wrappedGoal.b()) {
                        continue;
                    }
                    wrappedGoal.d();
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("before PathfinderGoalSelector/doTick()/block [7/12]", "after PathfinderGoalSelector/doTick()/enumset [2/2]", """
                // Paper start - remove streams from pathfindergoalselector
                goal_update_loop: for (Iterator<PathfinderGoalWrapped> iterator = this.d.iterator(); iterator.hasNext();) {
                    PathfinderGoalWrapped wrappedGoal = iterator.next();
                    if (wrappedGoal.g()) {
                        continue;
                    }
        """);
        source.replace("before PathfinderGoalSelector/doTick()/call getClass [2/2]", "after PathfinderGoalSelector/doTick()/pathfindergoalwrapped1", """
                    OptimizedSmallEnumSet<PathfinderGoal.Type> wrappedGoalSet = wrappedGoal.getGoalTypes();
        """);
        source.replace("before PathfinderGoalSelector/doTick()/call d", "after PathfinderGoalSelector/doTick()/block [11/12]", """
                    if (this.goalTypes.hasCommonElements(wrappedGoalSet)) {
                        continue;
                    }

                    long iterator1 = wrappedGoalSet.getBackingSet();
                    int wrappedGoalSize = wrappedGoalSet.size();
                    for (int i = 0; i < wrappedGoalSize; ++i) {
                        PathfinderGoal.Type type = PATHFINDER_GOAL_TYPES[Long.numberOfTrailingZeros(iterator1)];
                        iterator1 ^= com.destroystokyo.paper.util.math.IntegerUtil.getTrailingBit(iterator1);
                        PathfinderGoalWrapped wrapped = this.c.getOrDefault(type, PathfinderGoalSelector.b);
                        if (!wrapped.a(wrappedGoal)) {
                            continue goal_update_loop;
                        }
                    }

                    if (!wrappedGoal.a()) {
                        continue;
                    }

                    iterator1 = wrappedGoalSet.getBackingSet();
                    wrappedGoalSize = wrappedGoalSet.size();
                    for (int i = 0; i < wrappedGoalSize; ++i) {
                        PathfinderGoal.Type type = PATHFINDER_GOAL_TYPES[Long.numberOfTrailingZeros(iterator1)];
                        iterator1 ^= com.destroystokyo.paper.util.math.IntegerUtil.getTrailingBit(iterator1);
                        PathfinderGoalWrapped wrapped = this.c.getOrDefault(type, PathfinderGoalSelector.b);

                        wrapped.d();
                        this.c.put(type, wrappedGoal);
                    }

                    wrappedGoal.c();
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("PathfinderGoalSelector/doTick()/call c [3/3]", """
                // Paper start - remove streams from pathfindergoalselector
                for (Iterator<PathfinderGoalWrapped> iterator = this.d.iterator(); iterator.hasNext();) {
                    PathfinderGoalWrapped wrappedGoal = iterator.next();
                    if (wrappedGoal.g()) {
                        wrappedGoal.e();
                    }
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.insert("before PathfinderGoalSelector/c()", """
            public Stream<PathfinderGoalWrapped> getExecutingGoals() {return c();} // Paper - OBFHELPER
        """);
        source.replace("head PathfinderGoalSelector/a(PathfinderGoal.Type)", "tail PathfinderGoalSelector/a(PathfinderGoal.Type)", """
                this.goalTypes.addUnchecked(pathfindergoal_type); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("head PathfinderGoalSelector/b(PathfinderGoal.Type)", "tail PathfinderGoalSelector/b(PathfinderGoal.Type)", """
                this.goalTypes.removeUnchecked(pathfindergoal_type); // Paper - remove streams from pathfindergoalselector
        """);
    }
}
