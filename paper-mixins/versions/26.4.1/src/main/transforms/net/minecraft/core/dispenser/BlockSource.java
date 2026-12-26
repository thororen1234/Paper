package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockSource/pos", """
        public record BlockSource(ServerLevel level, BlockPos pos, BlockState state, DispenserBlockEntity blockEntity, DispenseBehavior.@org.jspecify.annotations.Nullable DispenseBehaviourLookup behaviourLookup) { // Paper - Dispense events
        """);
    }
}
