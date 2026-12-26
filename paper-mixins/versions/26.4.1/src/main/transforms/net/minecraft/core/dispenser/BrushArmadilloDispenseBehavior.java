package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrushArmadilloDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BrushArmadilloDispenseBehavior/execute(BlockSource, ItemStack)/call brushOffScute", """
                    // Paper start - BlockDispenseEvent
                    if (armadillo.probeBrushOffScute(null, dispensed)) {
                        org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                        org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed);

                        org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), armadillo.getBukkitEntity());
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) return DispenseResult.stoppingFailure();

                        if (!event.getItem().equals(craftItem)) {
                            // Chain to handler for new item
                            ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                        }
                        armadillo.brushOffScute(null, dispensed); // Copy from if to actually affect entity.
                        // Paper end - BlockDispenseEvent
        """);
    }
}
