package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceMinecartDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlaceMinecartDispenseBehavior/execute(BlockSource, ItemStack)/call createMinecart", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1); // Paper - shrink below and single item in event
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(spawnPos));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return DispenseResult.stoppingFailure();

                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                }

                singleItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                // CraftBukkit end
                AbstractMinecart minecart = AbstractMinecart.createMinecart(level, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), EntitySpawnReason.DISPENSER, singleItemStack, null); // CraftBukkit - apply event velocity
        """);
        source.replace("before PlaceMinecartDispenseBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after PlaceMinecartDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (level.addFreshEntity(minecart) && shrink) dispensed.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
