package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FillBucketDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FillBucketDispenseBehavior/execute(BlockSource, ItemStack)/call pickupBlock", """
                    ItemStack pickup = pickupSource.pickupBlock(null, org.bukkit.craftbukkit.util.DummyLevelAccessor.INSTANCE, target, blockState); // CraftBukkit
        """);
        source.insert("before FillBucketDispenseBehavior/execute(BlockSource, ItemStack)/call ifPresent", """
                    // Paper start - Call BlockDispenseEvent
                    final DispenseBehavior.DispenseResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                    if (result != null) return result;
                    // Paper end - Call BlockDispenseEvent

        """);
        source.insert("before FillBucketDispenseBehavior/execute(BlockSource, ItemStack)/call getItem", """
                    pickup = pickupSource.pickupBlock(null, level, target, blockState); // CraftBukkit - from above
        """);
    }
}
