package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GateBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GateBehavior/behaviors", "before GateBehavior/status", """
            private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>(false); // Paper - don't use a clone
        """);
        source.replace("GateBehavior/tryStart(ServerLevel, E, long)/call stream", """
                    this.runningPolicy.apply(this.behaviors.entries, world, entity, time);
        """);
        source.replace("after GateBehavior/tickOrStop(ServerLevel, E, long)/time", "before GateBehavior/tickOrStop(ServerLevel, E, long)/if", """
                // Paper start
                for (BehaviorControl<? super E> task : this.behaviors) {
                    if (task.getStatus() == Behavior.Status.RUNNING) {
                        task.tickOrStop(world, entity, time);
                    }
                }
                // Paper end
        """);
        source.replace("after GateBehavior/doStop(ServerLevel, E, long)/assignment", "before GateBehavior/doStop(ServerLevel, E, long)/call getBrain", """
                for (BehaviorControl<? super E> behavior : this.behaviors) {
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        behavior.doStop(world, entity, time);
                    }
                }
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [1/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call findFirst", """
                    // Paper start - remove streams
                    public <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<BehaviorControl<? super E>>> tasks, ServerLevel world, E entity, long time) {
                        for (ShufflingList.WeightedEntry<BehaviorControl<? super E>> task : tasks) {
                            final BehaviorControl<? super E> behavior = task.getData();
                            if (behavior.getStatus() == Behavior.Status.STOPPED && behavior.tryStart(world, entity, time)) {
                                break;
                            }
                        }
                        // Paper end - remove streams
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long) [2/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)/call forEach", """
                    // Paper start - remove streams
                    public <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<BehaviorControl<? super E>>> tasks, ServerLevel world, E entity, long time) {
                        for (ShufflingList.WeightedEntry<BehaviorControl<? super E>> task : tasks) {
                            final BehaviorControl<? super E> behavior = task.getData();
                            if (behavior.getStatus() == Behavior.Status.STOPPED) {
                                behavior.tryStart(world, entity, time);
                            }
                        }
                        // Paper end - remove streams
        """);
        source.replace("tail GateBehavior/RunningPolicy/apply(Stream<BehaviorControl<? super E>>, ServerLevel, E, long)", "tail GateBehavior/RunningPolicy", """
                public abstract <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<BehaviorControl<? super E>>> tasks, ServerLevel world, E entity, long time); // Paper - remove streams
        """);
    }
}
