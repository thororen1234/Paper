package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseBehaviorBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("DispenseBehaviorBoat/a(ISourceBlock, ItemStack)/entityboat", """
                // EntityBoat entityboat = new EntityBoat(world, d0, d1 + d3, d2);
                // CraftBukkit start
                ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d0, d1 + d3, d2));
                if (!BlockDispenser.eventFired) {
                    world.getServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    itemstack.add(1);
                    return itemstack;
                }

                if (!event.getItem().equals(craftItem)) {
                    itemstack.add(1);
                    // Chain to handler for new item
                    ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                    if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                        idispensebehavior.dispense(isourceblock, eventStack);
                        return itemstack;
                    }
                }

                EntityBoat entityboat = new EntityBoat(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ());
                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after DispenseBehaviorBoat/a(ISourceBlock, ItemStack)/call n", "after DispenseBehaviorBoat/a(ISourceBlock, ItemStack)/int_literal",
            //?} else {
            /*"after DispenseBehaviorBoat/a(ISourceBlock, ItemStack)/call l", "after DispenseBehaviorBoat/a(ISourceBlock, ItemStack)/int_literal",
            *///?}
            """
                if (!world.addEntity(entityboat)) itemstack.add(1); // CraftBukkit
                // itemstack.subtract(1); // CraftBukkit - handled during event processing
        """);
    }
}
