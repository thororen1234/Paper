package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/abstractMinecart", """
                ItemStack itemstack1 = item.copyWithCount(1); // Paper - shrink below and single item in event
                org.bukkit.block.Block block2 = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack1);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block2, craftItem.clone(), new org.bukkit.util.Vector(vec31.x, vec31.y, vec31.z));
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
                    DispenseItemBehavior dispenseItemBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                    if (dispenseItemBehavior != DispenseItemBehavior.NOOP && dispenseItemBehavior != this) {
                        dispenseItemBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }

                itemstack1 = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                AbstractMinecart abstractMinecart = AbstractMinecart.createMinecart(serverLevel, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.entityType, EntitySpawnReason.DISPENSER, itemstack1, null);

        """);
        source.replace("before MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "after MinecartDispenseItemBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    if (serverLevel.addFreshEntity(abstractMinecart) && shrink) item.shrink(1); // Paper - if entity add was successful and supposed to shrink
                    // CraftBukkit end
        """);
    }
}
