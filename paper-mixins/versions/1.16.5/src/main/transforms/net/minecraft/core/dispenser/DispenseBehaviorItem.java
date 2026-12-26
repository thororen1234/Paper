package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseBehaviorItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DispenseBehaviorItem", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftVector;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end

        """);
        source.insert("head DispenseBehaviorItem", """
            private EnumDirection enumdirection; // Paper
        """);
        source.insert("head DispenseBehaviorItem/dispense(ISourceBlock, ItemStack)/block", """
                enumdirection = isourceblock.getBlockData().get(BlockDispenser.FACING); // Paper - cache facing direction
        """);
        source.replace("before DispenseBehaviorItem/dispense(ISourceBlock, ItemStack)/call get", "before DispenseBehaviorItem/dispense(ISourceBlock, ItemStack)/return", """
                this.a(isourceblock, enumdirection); // Paper - cache facing direction
        """);
        source.replace("head DispenseBehaviorItem/a(ISourceBlock, ItemStack)", "after DispenseBehaviorItem/a(ISourceBlock, ItemStack)/call get", """
                // Paper - cached enum direction
        """);
        source.replace("before DispenseBehaviorItem/a(ISourceBlock, ItemStack)/call getWorld", "before DispenseBehaviorItem/a(ISourceBlock, ItemStack)/return", """
                // CraftBukkit start
                if (!a(isourceblock.getWorld(), itemstack1, 6, enumdirection, isourceblock)) {
                    itemstack.add(1);
                }
                // CraftBukkit end
        """);
        source.replace("before DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)", "head DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)", """
            // CraftBukkit start - void -> boolean return, IPosition -> ISourceBlock last argument
            public static boolean a(World world, ItemStack itemstack, int i, EnumDirection enumdirection, ISourceBlock isourceblock) {
                if (itemstack.isEmpty()) return true;
                IPosition iposition = BlockDispenser.a(isourceblock);
                // CraftBukkit end
        """);
        source.insert("after DispenseBehaviorItem/a(World, ItemStack, int, EnumDirection, IPosition)/type_cast", """

                // CraftBukkit start
                org.bukkit.block.Block block = world.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack);

                BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), CraftVector.toBukkit(entityitem.getMot()));
                if (!BlockDispenser.eventFired) {
                    world.getServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    return false;
                }

                entityitem.setItemStack(CraftItemStack.asNMSCopy(event.getItem()));
                entityitem.setMot(CraftVector.toNMS(event.getVelocity()));

                if (!event.getItem().getType().equals(craftItem.getType())) {
                    // Chain to handler for new item
                    ItemStack eventStack = CraftItemStack.asNMSCopy(event.getItem());
                    IDispenseBehavior idispensebehavior = (IDispenseBehavior) BlockDispenser.REGISTRY.get(eventStack.getItem());
                    if (idispensebehavior != IDispenseBehavior.NONE && idispensebehavior.getClass() != DispenseBehaviorItem.class) {
                        idispensebehavior.dispense(isourceblock, eventStack);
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
