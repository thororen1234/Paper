package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/call createMinecart", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1); // Paper - shrink below and single item in event
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(spawnPos));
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

                singleItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
        """);
        source.replace("MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/use spawnPos", """
                    level, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.entityType, EntitySpawnReason.DISPENSER, singleItemStack, null
        """);
        source.replace("before MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (level.addFreshEntity(minecart) && shrink) dispensed.shrink(1); // Paper - if entity add was successful and supposed to shrink
                    // CraftBukkit end
        """);
    }
}
