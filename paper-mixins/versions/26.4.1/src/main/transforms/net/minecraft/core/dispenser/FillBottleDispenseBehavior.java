package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FillBottleDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FillBottleDispenseBehavior/execute(BlockSource, ItemStack)/call releaseBeesAndResetHoneyLevel", """
                    // Paper start - Call BlockDispenseEvent
                    DispenseResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this);
                    if (result != null) return result;
                    // Paper end - Call BlockDispenseEvent
        """);
        source.replace("FillBottleDispenseBehavior/execute(BlockSource, ItemStack)/call createItemStack", """
                        // Paper start - Call BlockDispenseEvent
                        ? java.util.Objects.requireNonNullElseGet(
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, target, dispensed, this),
                            () -> this.takeLiquid(source, dispensed, PotionContents.createItemStack(Items.POTION, Potions.WATER))
                        )
                        // Paper end - Call BlockDispenseEvent
        """);
    }
}
