package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GateBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GateBehavior/behaviors", """
            private final ShufflingList<Behavior<? super E>> behaviors = new ShufflingList<>(false); // Paper  - don't use a clone
        """);
        source.replace("after GateBehavior/canStillUse(ServerLevel, E, long)/time", "tail GateBehavior/canStillUse(ServerLevel, E, long)", """
                // Paper start - remove streams
                List<ShufflingList.WeightedEntry<Behavior<? super E>>> entries = this.behaviors.entries;
                for (int i = 0; i < entries.size(); i++) {
                    ShufflingList.WeightedEntry<Behavior<? super E>> entry = entries.get(i);
                    Behavior<? super E> behavior = entry.getData();
                    if (behavior.getStatus() == Status.RUNNING) {
                        if (behavior.canStillUse(world, entity, time)) {
                            return true;
                        }
                    }
                }
                return false;
                // Paper end - remove streams
        """);
        source.replace("before GateBehavior/start(ServerLevel, E, long)/call stream", "tail GateBehavior/start(ServerLevel, E, long)", """
                this.runningPolicy.apply(this.behaviors.entries, world, entity, time); // Paper - remove streams
        """);
        source.replace("after GateBehavior/tick(ServerLevel, E, long)/time", "tail GateBehavior/tick(ServerLevel, E, long)", """
                // Paper start - remove streams
                List<ShufflingList.WeightedEntry<Behavior<? super E>>> entries = this.behaviors.entries;
                for (int i = 0; i < entries.size(); i++) {
                    ShufflingList.WeightedEntry<Behavior<? super E>> entry = entries.get(i);
                    Behavior<? super E> behavior = entry.getData();
                    if (behavior.getStatus() == Status.RUNNING) {
                        behavior.tickOrStop(world, entity, time);
                    }
                }
                // Paper end - remove streams
        """);
        source.replace("after GateBehavior/stop(ServerLevel, E, long)/time", "before GateBehavior/stop(ServerLevel, E, long)/call getBrain", """
                // Paper start - remove streams
                List<ShufflingList.WeightedEntry<Behavior<? super E>>> entries = this.behaviors.entries;
                for (int i = 0; i < entries.size(); i++) {
                    ShufflingList.WeightedEntry<Behavior<? super E>> entry = entries.get(i);
                    Behavior<? super E> behavior = entry.getData();
                    if (behavior.getStatus() == Status.RUNNING) {
                        behavior.doStop(world, entity, time);
                    }
                }
                // Paper end - remove streams
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<Behavior<? super E>>, ServerLevel, E, long) [1/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<Behavior<? super E>>, ServerLevel, E, long)/call findFirst", """
                    // Paper start - remove streams
                    public <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<Behavior<? super E>>> tasks, ServerLevel world, E entity, long time) {
                        for (int i = 0; i < tasks.size(); i++) {
                            ShufflingList.WeightedEntry<Behavior<? super E>> task = tasks.get(i);
                            Behavior<? super E> behavior = task.getData();
                            if (behavior.getStatus() == Status.STOPPED && behavior.tryStart(world, entity, time)) {
                                break;
                            }
                        }
                        // Paper end - remove streams
        """);
        source.replace("head GateBehavior/RunningPolicy/anonymous/apply(Stream<Behavior<? super E>>, ServerLevel, E, long) [2/2]", "after GateBehavior/RunningPolicy/anonymous/apply(Stream<Behavior<? super E>>, ServerLevel, E, long)/call forEach", """
                    // Paper start - remove streams
                    public <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<Behavior<? super E>>> tasks, ServerLevel world, E entity, long time) {
                        for (int i = 0; i < tasks.size(); i++) {
                            ShufflingList.WeightedEntry<Behavior<? super E>> task = tasks.get(i);
                            Behavior<? super E> behavior = task.getData();
                            if (behavior.getStatus() == Status.STOPPED) {
                                behavior.tryStart(world, entity, time);
                            }
                        }
                        // Paper end - remove streams
        """);
        source.replace("tail GateBehavior/RunningPolicy/apply(Stream<Behavior<? super E>>, ServerLevel, E, long)", "tail GateBehavior/RunningPolicy", """
                public abstract <E extends LivingEntity> void apply(List<ShufflingList.WeightedEntry<Behavior<? super E>>> tasks, ServerLevel world, E entity, long time); // Paper - remove streams
        """);
    }
}
