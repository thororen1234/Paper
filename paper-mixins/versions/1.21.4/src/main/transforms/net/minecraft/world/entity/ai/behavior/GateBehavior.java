package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GateBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GateBehavior/behaviors", """
            private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>(false); // Paper - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.replace("GateBehavior/tryStart(ServerLevel, E, long)/use level", """
                    this.runningPolicy.apply(this.behaviors, level, entity, gameTime); // Paper - Perf: Remove streams from hot code
        """);
        source.replace("before GateBehavior/tickOrStop(ServerLevel, E, long)/call filter", "after GateBehavior/tickOrStop(ServerLevel, E, long)/call forEach", """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> behavior : this.behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.tickOrStop(level, entity, gameTime);
                    }
                }
                // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("before GateBehavior/doStop(ServerLevel, E, long)/call filter", "tail GateBehavior/doStop(ServerLevel, E, long)", """
                // Paper start - Perf: Remove streams from hot code
                for (final BehaviorControl<? super E> behavior : this.behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.doStop(level, entity, gameTime);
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
                    public <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> behaviors, ServerLevel level, E owner, long gameTime) {
                        for (final BehaviorControl<? super E> behavior : behaviors) {
                            if (behavior.getStatus() == Behavior.Status.STOPPED && behavior.tryStart(level, owner, gameTime)) {
                                break;
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("head GateBehavior/RunningPolicy/anonymous [2/2]", """
                    // Paper start - Perf: Remove streams from hot code
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [2/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call forEach", """
                    public <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> behaviors, ServerLevel level, E owner, long gameTime) {
                        for (final BehaviorControl<? super E> behavior : behaviors) {
                            if (behavior.getStatus() == Behavior.Status.STOPPED) {
                                behavior.tryStart(level, owner, gameTime);
                            }
                        }
                        // Paper end - Perf: Remove streams from hot code
        """);
        source.replace("tail GateBehavior/RunningPolicy/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)", "tail GateBehavior/RunningPolicy", """
                public abstract <E extends LivingEntity> void apply(ShufflingList<BehaviorControl<? super E>> behaviors, ServerLevel level, E owner, long gameTime); // Paper - Perf: Remove streams from hot code
        """);
    }
}
