package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call spawnProjectileUsingShoot", "after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                ItemStack singleItemStack = dispensed.copyWithCount(1); // Paper - shrink below and single item in event
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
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

                // SPIGOT-7923: Avoid create projectiles with empty item
                if (!singleItemStack.isEmpty()) {
                    Projectile projectile = this.projectileItem.asProjectile(level, position, org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()), direction); // Paper - track changed items in the dispense event; unwrap is safe here because all uses of the stack make their own copies
                    Projectile.Delayed<Projectile> delayedProjectile = Projectile.spawnProjectileUsingShootDelayed(projectile, level, singleItemStack, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.dispenseConfig.power(), this.dispenseConfig.uncertainty());
                    projectile.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource(source.blockEntity());
                    delayedProjectile.spawn();
                }
                if (shrink) dispensed.shrink(1);
                // CraftBukkit end
        """);
    }
}
