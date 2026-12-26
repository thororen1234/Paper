package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpawnMobDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpawnMobDispenseBehavior/execute(BlockSource, ItemStack)/try", """
                // Paper start - block dispense event
                ItemStack singleDispensed = dispensed.copyWithCount(1);
                final org.bukkit.inventory.ItemStack eventItemCopy = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleDispensed);
                final org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(
                    org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos()),
                    eventItemCopy.clone(),
                    new org.bukkit.util.Vector(0, 0, 0)
                );
                if (!event.callEvent()) return DispenseResult.stoppingFailure();

                final boolean shrink = event.getItem().equals(eventItemCopy);
                if (!shrink) {
                    final ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem());
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);

                    type = TypedEntityData.getType(eventStack);
                    if (type == null) return DispenseResult.redispense(eventStack.copy());
                    singleDispensed = eventStack;
                }
                // Paper end - block dispense event
        """);
        source.replace("SpawnMobDispenseBehavior/execute(BlockSource, ItemStack)/call relative", """
                        source.level(), singleDispensed, null, source.pos().relative(direction), EntitySpawnReason.DISPENSER, direction != Direction.UP, false // Paper - block dispense event - update used item stack
        """);
        source.replace("SpawnMobDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                if (shrink) dispensed.shrink(1); // Paper - block dispense event - only shrink if above logic requires it.
        """);
    }
}
