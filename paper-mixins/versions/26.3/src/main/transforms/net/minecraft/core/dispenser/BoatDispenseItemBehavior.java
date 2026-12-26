package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call create", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1);
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(spawnX, spawnY + yOffset, spawnZ));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return dispensed;
                }

                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(source, eventStack);
                        return dispensed;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call setInitialPos", """
                    boat.setInitialPos(event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ()); // CraftBukkit
        """);
        source.replace("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (level.addFreshEntity(boat) && shrink) dispensed.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
