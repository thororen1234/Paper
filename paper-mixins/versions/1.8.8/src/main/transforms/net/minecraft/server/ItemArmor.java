package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemArmor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("after ItemArmor/anonymous/b(ISourceBlock, ItemStack)/i1", "after ItemArmor/anonymous/b(ISourceBlock, ItemStack)/itemstack1", """

                        // CraftBukkit start
                        ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                        World world = isourceblock.getWorld();
                        org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                        BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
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
                        // CraftBukkit end
        """);
        source.replace("ItemArmor/anonymous/b(ISourceBlock, ItemStack)/prefix_decrement", """
                        // --itemstack.count; // CraftBukkit - handled above
        """);
    }
}
