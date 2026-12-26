package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("ItemMinecart/anonymous/b(ISourceBlock, ItemStack)/call getItem", """
                    // CraftBukkit start
                    // EntityMinecartAbstract entityminecartabstract = EntityMinecartAbstract.a(world, d0, d1 + d3, d2, ((ItemMinecart) itemstack.getItem()).b);
                    ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                    org.bukkit.block.Block block2 = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                    CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                    BlockDispenseEvent event = new BlockDispenseEvent(block2, craftItem.clone(), new org.bukkit.util.Vector(d0, d1 + d3, d2));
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
                    EntityMinecartAbstract entityminecartabstract = EntityMinecartAbstract.a(world, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), ((ItemMinecart) itemstack1.getItem()).b);
        """);
        source.replace("ItemMinecart/anonymous/b(ISourceBlock, ItemStack)/int_literal", """
                    // itemstack.a(1); // CraftBukkit - handled during event processing
                    // CraftBukkit end
        """);
        //? if >= 1.9.4 {
        source.insert("before ItemMinecart/a(ItemStack, EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/plus", """
                        // CraftBukkit start - Minecarts
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, blockposition, enumdirection, itemstack, enumhand);

                        if (event.isCancelled()) {
                            return EnumInteractionResult.PASS;
                        }
                        // CraftBukkit end

        """);
        //?} else {
        /*source.insert("before ItemMinecart/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/plus", """
                        // CraftBukkit start - Minecarts
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(entityhuman, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, blockposition, enumdirection, itemstack);

                        if (event.isCancelled()) {
                            return false;
                        }
                        // CraftBukkit end

        """);
        *///?}
    }
}
