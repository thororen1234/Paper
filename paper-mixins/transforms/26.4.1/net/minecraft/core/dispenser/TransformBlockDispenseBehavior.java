package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TransformBlockDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TransformBlockDispenseBehavior/execute(BlockSource, ItemStack)/call value", """
                // Paper start - BlockDispenseEvent
                final DispenseResult[] res = new DispenseResult[]{null};
                final boolean[] called = new boolean[]{false};
                final InteractionResult interactionResult = this.transformer.value().transformBlock(context, (_, _, _, _) -> {
                    if (called[0]) return null;
                    called[0] = true;

                    res[0] = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, pos, dispensed, this);
                    return res[0] == null ? null : net.minecraft.world.InteractionResult.PASS; // Early return if cancelled / blocked
                });
                if (res[0] != null) return res[0];
                return interactionResult instanceof InteractionResult.Success success
                // Paper end - BlockDispenseEvent
        """);
    }
}
