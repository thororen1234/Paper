package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseBehaviorItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("before DispenseBehaviorItem/b(ISourceBlock, ItemStack)/call getWorld", "before DispenseBehaviorItem/b(ISourceBlock, ItemStack)/return",
        //? if >= 1.11.2 {
            """
                // CraftBukkit start
                if (!a(isourceblock.getWorld(), itemstack1, 6, enumdirection, isourceblock)) {
                    itemstack.add(1);
                }
                // CraftBukkit end
        """);
        //?} else {
        /*    """
                // CraftBukkit start
                if (!a(isourceblock.getWorld(), itemstack1, 6, enumdirection, isourceblock)) {
                    itemstack.count++;
                }
                // CraftBukkit end
        """);
        *///?}
        source.replace("before DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)", "head DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)", """
            // CraftBukkit start - void -> boolean return, IPosition -> ISourceBlock last argument
            public static boolean a(World world, ItemStack itemstack, int i, EnumDirection enumdirection, ISourceBlock isourceblock) {
                IPosition iposition = BlockDispenser.a(isourceblock);
                // CraftBukkit end
        """);
        source.insert("before DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)/call addEntity", """

                // CraftBukkit start
                org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(entityitem.motX, entityitem.motY, entityitem.motZ));
                if (!BlockDispenser.eventFired) {
                    world.getServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    return false;
                }

                entityitem.setItemStack(CraftItemStack.asNMSCopy(event.getItem()));
                entityitem.motX = event.getVelocity().getX();
                entityitem.motY = event.getVelocity().getY();
                entityitem.motZ = event.getVelocity().getZ();

                if (!event.getItem().getType().equals(craftItem.getType())) {
                    // Chain to handler for new item
                    ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                    if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior.getClass() != DispenseBehaviorItem.class) {
                        idispensebehavior.a(isourceblock, eventStack);
                    } else {
                        world.addEntity(entityitem);
                    }
                    return false;
                }

        """);
        source.insert("tail DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)", """

                return true;
                // CraftBukkit end
        """);
    }
}
