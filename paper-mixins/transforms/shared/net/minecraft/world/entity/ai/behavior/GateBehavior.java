package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GateBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("GateBehavior/behaviors", """
                private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>(false); // Paper - Fix Concurrency issue in ShufflingList during worldgen
            """);
        }
        source.replace("GateBehavior/tryStart(ServerLevel, E, long)/call stream", """
                    this.runningPolicy.apply(this.behaviors, level, body, timestamp); // Paper - Perf: Remove streams from hot code
        """);
        source.replace("before GateBehavior/tickOrStop(ServerLevel, E, long)/call filter", "after GateBehavior/tickOrStop(ServerLevel, E, long)/call noneMatch", """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> behavior : this.behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.tickOrStop(level, body, timestamp);
                    }
                }
                // Paper end - Perf: Remove streams from hot code
                if (this.behaviors.stream().noneMatch(behavior -> behavior.getStatus() == Behavior.Status.RUNNING)) {
        """);
        source.replace("before GateBehavior/doStop(ServerLevel, E, long)/call filter", "after GateBehavior/doStop(ServerLevel, E, long)/call getBrain", """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> behavior : this.behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.doStop(level, body, timestamp);
                    }
                }
                for (final MemoryModuleType<?> exitErasedMemory : this.exitErasedMemories) {
                    body.getBrain().eraseMemory(exitErasedMemory);
                }
                // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("before GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [1/2]", """
                    // Paper start - Perf: Remove streams from hot code
        """);
        source.replace("GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/body [1/2]", """
                        final ShufflingList<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp
        """);
        source.replace("GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call findFirst", """
                        for (final BehaviorControl<? super E> behavior : behaviors) {
                            if (behavior.getStatus() == Behavior.Status.STOPPED && behavior.tryStart(level, body, timestamp)) {
                                break;
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("before GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [2/2]", """
                    // Paper start - Perf: Remove streams from hot code
        """);
        source.replace("GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/body [2/2]", """
                        final ShufflingList<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp
        """);
        source.replace("GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call forEach", """
                        for (final BehaviorControl<? super E> behavior : behaviors) {
                            if (behavior.getStatus() == Behavior.Status.STOPPED) {
                                behavior.tryStart(level, body, timestamp);
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("GateBehavior/RunningPolicy/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/body", """
                    final ShufflingList<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E body, final long timestamp // Paper - Perf: Remove streams from hot code
        """);
    }
}
