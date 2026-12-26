package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access properties", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("ItemMinecart/anonymous/a(ISourceBlock, ItemStack)/call getItem", """
                    // CraftBukkit start
                    // EntityMinecartAbstract entityminecartabstract = EntityMinecartAbstract.a(world, d0, d1 + d3, d2, ((ItemMinecart) itemstack.getItem()).b);
                    ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                    org.bukkit.block.Block block2 = worldserver.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                    CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                    BlockDispenseEvent event = new BlockDispenseEvent(block2, craftItem.clone(), new org.bukkit.util.Vector(d0, d1 + d3, d2));
                    if (!BlockDispenser.eventFired) {
                        worldserver.getServer().getPluginManager().callEvent(event);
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

                    itemstack1 = CraftItemStack.asNMSCopy(event.getItem());
                    EntityMinecartAbstract entityminecartabstract = EntityMinecartAbstract.a(worldserver, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), ((ItemMinecart) itemstack1.getItem()).b);
        """);
        source.replace("before ItemMinecart/anonymous/a(ISourceBlock, ItemStack)/call addEntity", "after ItemMinecart/anonymous/a(ISourceBlock, ItemStack)/int_literal", """
                    if (!worldserver.addEntity(entityminecartabstract)) itemstack.add(1);
                    // itemstack.subtract(1); // CraftBukkit - handled during event processing
                    // CraftBukkit end
        """);
        source.replace("ItemMinecart/a(ItemActionContext)/call addEntity", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(itemactioncontext, entityminecartabstract).isCancelled()) {
                            return EnumInteractionResult.FAIL;
                        }
                        // CraftBukkit end
                        if (!world.addEntity(entityminecartabstract)) return EnumInteractionResult.PASS; // CraftBukkit
        """);
    }
}
