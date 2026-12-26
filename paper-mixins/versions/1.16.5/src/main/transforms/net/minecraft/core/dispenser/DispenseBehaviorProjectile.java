package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseBehaviorProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access block", """

        // CraftBukkit start
        import net.minecraft.world.entity.Entity;
        import net.minecraft.world.level.block.entity.TileEntityDispenser;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.block.BlockDispenseEvent;
        // CraftBukkit end
        """);
        source.replace("DispenseBehaviorProjectile/a(ISourceBlock, ItemStack)/plus", """
                // iprojectile.shoot((double) enumdirection.getAdjacentX(), (double) ((float) enumdirection.getAdjacentY() + 0.1F), (double) enumdirection.getAdjacentZ(), this.getPower(), this.a());
                // CraftBukkit start
                ItemStack itemstack1 = itemstack.cloneAndSubtract(1);
                org.bukkit.block.Block block = worldserver.getWorld().getBlockAt(isourceblock.getBlockPosition().getX(), isourceblock.getBlockPosition().getY(), isourceblock.getBlockPosition().getZ());
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(itemstack1);

                BlockDispenseEvent event = new BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector((double) enumdirection.getAdjacentX(), (double) ((float) enumdirection.getAdjacentY() + 0.1F), (double) enumdirection.getAdjacentZ()));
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

                iprojectile.shoot(event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.getPower(), this.a());
                ((Entity) iprojectile).projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource((TileEntityDispenser) isourceblock.getTileEntity());
                // CraftBukkit end
        """);
        source.replace("before DispenseBehaviorProjectile/a(ISourceBlock, ItemStack)/int_literal", "before DispenseBehaviorProjectile/a(ISourceBlock, ItemStack)/return", """
                // itemstack.subtract(1); // CraftBukkit - Handled during event processing
        """);
    }
}
