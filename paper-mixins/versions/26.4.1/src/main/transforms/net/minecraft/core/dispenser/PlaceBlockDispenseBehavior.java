package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceBlockDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlaceBlockDispenseBehavior/execute(BlockSource, ItemStack)/try", """
                    // CraftBukkit start
                    org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos());
                    org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed.copyWithCount(1));

                    org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(relativePos));
                    source.level().getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) return DispenseResult.stoppingFailure();

                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    if (!event.getItem().equals(craftItem)) {
                        // Chain to handler for new item
                        if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                    }
                    if (!(eventStack.getItem() instanceof final BlockItem newBlockItem)) return DispenseResult.redispense(eventStack);
                    // CraftBukkit end

        """);
        source.replace("PlaceBlockDispenseBehavior/execute(BlockSource, ItemStack)/call place", """
                        boolean placed = newBlockItem.place(new DirectionalPlaceContext(source.level(), relativePos, facing, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), clickedFace)).consumesAction(); // Paper - BlockDispenseEvent
        """);
        source.insert("before PlaceBlockDispenseBehavior/execute(BlockSource, ItemStack)/call success", """
                            dispensed.shrink(1); // Paper - BlockDispenseEvent - vanilla shrink is in the place function above, manually handle it here
        """);
    }
}
