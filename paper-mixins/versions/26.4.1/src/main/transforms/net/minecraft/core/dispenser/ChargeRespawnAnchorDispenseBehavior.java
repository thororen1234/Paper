package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChargeRespawnAnchorDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChargeRespawnAnchorDispenseBehavior/execute(BlockSource, ItemStack)/call charge", """
                        // Paper start - Call BlockDispenseEvent
                        DispenseResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEvent(source, pos, dispensed, this);
                        if (result != null) return result;
                        // Paper end - Call BlockDispenseEvent
        """);
    }
}
