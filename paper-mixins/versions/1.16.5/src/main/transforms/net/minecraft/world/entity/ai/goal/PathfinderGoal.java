package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import com.destroystokyo.paper.util.set.OptimizedSmallEnumSet; // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("PathfinderGoal/a", """
            private final EnumSet<PathfinderGoal.Type> a = EnumSet.noneOf(PathfinderGoal.Type.class); // Paper unused, but dummy to prevent plugins from crashing as hard. Theyll need to support paper in a special case if this is super important, but really doesn't seem like it would be.
            private final OptimizedSmallEnumSet<Type> goalTypes = new OptimizedSmallEnumSet<>(PathfinderGoal.Type.class); // Paper - remove streams from pathfindergoalselector
        """);
        source.replace("tail PathfinderGoal/<init>()", "head PathfinderGoal/<init>()", """
            // Paper start make sure goaltypes is never empty
            public PathfinderGoal() {
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Type.UNKNOWN_BEHAVIOR);
                }
            }
            // paper end
        """);
        source.replace("tail PathfinderGoal/a()", "head PathfinderGoal/a()", """
            public boolean a() { return this.shouldActivate(); } public boolean shouldActivate() { return false;} public boolean shouldActivate2() { return a(); } // Paper - OBFHELPER, for both directions...
        """);
        source.replace("before PathfinderGoal/b()", "head PathfinderGoal/b()", """
            public boolean b() { return this.shouldStayActive(); } public boolean shouldStayActive2() { return b(); } public boolean shouldStayActive() { // Paper - OBFHELPER, for both directions...
        """);
        source.replace("tail PathfinderGoal/c()", "head PathfinderGoal/c()", """
            public void c() { this.start(); } public void start() {} // Paper - OBFHELPER
        """);
        source.replace("tail PathfinderGoal/d()", "head PathfinderGoal/d()", """
            public final void onTaskResetObfHelper() { d(); } // Paper - OBFHELPER
            public void d() {
                onTaskReset(); // Paper
            }
            public void onTaskReset() {} // Paper
        """);
        source.replace("tail PathfinderGoal/e()", "head PathfinderGoal/e()", """
            public void e() { this.tick(); } public void tick() {} // Paper OBFHELPER
        """);
        source.replace("before PathfinderGoal/a(EnumSet<PathfinderGoal.Type>)", "tail PathfinderGoal/a(EnumSet<PathfinderGoal.Type>)", """
            public void a(EnumSet<PathfinderGoal.Type> enumset) { this.setTypes(enumset); } public void setTypes(EnumSet<PathfinderGoal.Type> enumset) { // Paper - OBFHELPER
                // Paper start - remove streams from pathfindergoalselector
                this.goalTypes.clear();
                this.goalTypes.addAllUnchecked(enumset);
                // make sure its never empty
                if (this.goalTypes.size() == 0) {
                    this.goalTypes.addUnchecked(Type.UNKNOWN_BEHAVIOR);
                }
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("before PathfinderGoal/i()", "tail PathfinderGoal/i()", """
            // Paper start - remove streams from pathfindergoalselector
            public com.destroystokyo.paper.util.set.OptimizedSmallEnumSet<PathfinderGoal.Type> getGoalTypes() {
                return this.goalTypes;
                // Paper end - remove streams from pathfindergoalselector
        """);
        source.replace("PathfinderGoal/Type/MOVE", """
                MOVE, LOOK, JUMP, TARGET, UNKNOWN_BEHAVIOR; // Paper - add unknown
        """);
    }
}
