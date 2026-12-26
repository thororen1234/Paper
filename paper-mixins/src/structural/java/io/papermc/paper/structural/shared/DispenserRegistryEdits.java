package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class DispenserRegistryEdits {

    private DispenserRegistryEdits() {
    }

    public static void dispenseItem(final Source source) {
        source.replace("DispenserRegistry/b()/anonymous/b(ISourceBlock, ItemStack)/entityfireworks", """
                        // CraftBukkit start
                        World world = isourceblock.getWorld();
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(d0, d1, d2));
                        if (!BlockDispenser.eventFired) {
                            world.getServer().getPluginManager().callEvent(event);
                        }

                        if (event.isCancelled()) {
                            itemstack.count++;
                            return itemstack;
                        }

                        if (!event.getItem().equals(craftItem)) {
                            itemstack.count++;
                            // Chain to handler for new item
                            ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                            IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                            if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior != this) {
                                idispensebehavior.a(isourceblock, eventStack);
                                return itemstack;
                            }
                        }

                        itemstack1 = CraftItemStack.asNMSCopy(event.getItem());
                        EntityFireworks entityfireworks = new EntityFireworks(isourceblock.getWorld(), event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), itemstack1);
        """);
    }
}
