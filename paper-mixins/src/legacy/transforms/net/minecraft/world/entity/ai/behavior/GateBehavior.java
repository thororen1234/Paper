package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GateBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "GateBehavior/behaviors",
            //?} else {
            /*"before GateBehavior/behaviors", "before GateBehavior/status",
            *///?}
            """
            private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>(false); // Paper - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.replace(
            //? if >= 1.21.3 {
            "GateBehavior/tryStart(ServerLevel, E, long)/use time",
            //?} else {
            /*"GateBehavior/tryStart(ServerLevel, E, long)/call stream",
            *///?}
            """
                    this.runningPolicy.apply(this.behaviors, world, entity, time); // Paper - Perf: Remove streams from hot code
        """);
        source.replace(
            //? if >= 1.21.3 {
            "GateBehavior/tickOrStop(ServerLevel, E, long)/call filter",
            //?} else {
            /*"after GateBehavior/tickOrStop(ServerLevel, E, long)/time", "before GateBehavior/tickOrStop(ServerLevel, E, long)/if",
            *///?}
            """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> task : this.behaviors) {
                    if (task.getStatus() == Behavior.Status.RUNNING) {
                        task.tickOrStop(world, entity, time);
                    }
                }
                // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("before GateBehavior/doStop(ServerLevel, E, long)/task", "tail GateBehavior/doStop(ServerLevel, E, long)", """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> task : this.behaviors) {
                    if (task.getStatus() == Behavior.Status.RUNNING) {
                        task.doStop(world, entity, time);
                    }
                }
                for (final MemoryModuleType<?> exitErasedMemory : this.exitErasedMemories) {
                    entity.getBrain().eraseMemory(exitErasedMemory);
                }
                // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("head GateBehavior/RunningPolicy/anonymous [1/2]", """
                    // Paper start - Perf: Remove streams from hot code
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [1/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call findFirst", """
                    public <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> tasks, ServerLevel world, E entity, long time) {
                        for (final BehaviorControl<? super E> task : tasks) {
                            if (task.getStatus() == Behavior.Status.STOPPED && task.tryStart(world, entity, time)) {
                                break;
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("head GateBehavior/RunningPolicy/anonymous [2/2]", """
                    // Paper start - Perf: Remove streams from hot code
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [2/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call forEach", """
                    public <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> tasks, ServerLevel world, E entity, long time) {
                        for (final BehaviorControl<? super E> task : tasks) {
                            if (task.getStatus() == Behavior.Status.STOPPED) {
                                task.tryStart(world, entity, time);
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("tail GateBehavior/RunningPolicy/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)", "tail GateBehavior/RunningPolicy", """
                public abstract <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> tasks, ServerLevel world, E entity, long time); // Paper - Perf: Remove streams from hot code
        """);
    }
}
