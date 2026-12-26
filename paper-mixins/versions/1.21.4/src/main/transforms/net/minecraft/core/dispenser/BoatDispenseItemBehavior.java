package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call create", """
                // CraftBukkit start
                ItemStack singleItemStack = item.copyWithCount(1); // Paper - shrink at end and single item in event
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d1, d2 + d4, d3));
                if (!DispenserBlock.eventFired) {
                    serverLevel.getCraftServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    // stack.grow(1); // Paper - shrink below
                    return item;
                }

                boolean shrink = true; // Paper
                if (!event.getItem().equals(craftItem)) {
                    shrink = false; // Paper - shrink below
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/use d1", """
                    abstractBoat.setInitialPos(event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ()); // CraftBukkit
        """);
        source.replace("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (serverLevel.addFreshEntity(abstractBoat) && shrink) item.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
