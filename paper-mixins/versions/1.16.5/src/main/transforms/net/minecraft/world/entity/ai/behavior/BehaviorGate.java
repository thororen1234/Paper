package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorGate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BehaviorGate/d", "after BehaviorGate/e", """
            private final WeightedList<Behavior<? super E>> e = new WeightedList<>(false); // Paper - don't use a clone
        """);
        source.replace("BehaviorGate/c(WorldServer, E, long)/set", "");
        source.replace("before BehaviorGate/c(WorldServer, E, long)/member_reference", "tail BehaviorGate/c(WorldServer, E, long)", """
                this.b.forEach(behaviorcontroller::removeMemory); // Paper - decomp fix
        """);
        source.replace("before BehaviorGate/Order/<init>(Consumer)", "head BehaviorGate/Order/<init>(Consumer)", """
                private Order(Consumer<WeightedList<?>> consumer) { // Paper - decomp fix
        """);
    }
}
