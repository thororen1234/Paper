package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipSulfurCubeDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EquipSulfurCubeDispenseBehavior/execute(BlockSource, ItemStack)/call equipItem", """
                    // Paper start - Call BlockDispenseEvent
                    if (entity.canEquipItem(dispensed)) {
                        final io.papermc.paper.event.block.PaperBlockDispenseEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDispenseEventInspectable(source, pos, dispensed, this);
                        if (event.result != null) return event.result;
                        if (!entity.equipItem(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()))) continue; // Paper - only consume the item if the cube swallowed it
                    // Paper end - Call BlockDispenseEvent
        """);
    }
}
