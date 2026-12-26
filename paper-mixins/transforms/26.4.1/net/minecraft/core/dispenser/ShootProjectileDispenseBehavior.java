package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShootProjectileDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ShootProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call spawnProjectileUsingShoot", "after ShootProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call asProjectile", """
                    // Paper start - BlockDispenseEvent
                    ItemStack singleItemStack = dispensed.copyWithCount(1);
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                    org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                    org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) return DispenseResult.stoppingFailure();

                    boolean shrink = true;
                    if (!event.getItem().equals(craftItem)) {
                        shrink = false;
                        // Chain to handler for new item
                        ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                        if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                    }
                    final ItemStack projectileStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem());
                    if (!(projectileStack.getItem() instanceof final ProjectileItem newProjectileItem)) return DispenseResult.redispense(projectileStack);
                    // Paper end - BlockDispenseEvent
                    final Projectile.Delayed<Projectile> delayedProjectile = Projectile.spawnProjectileUsingShootDelayed( // Paper - projectile source
                        newProjectileItem.asProjectile(level, position, projectileStack, direction), // Paper - BlockDispenseEvent
        """);
        source.replace("before ShootProjectileDispenseBehavior/execute(BlockSource, ItemStack)/use dispensed [3/5]", "after ShootProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call getStepZ", """
                        // Paper start - BlockDispenseEvent
                        projectileStack,
                        event.getVelocity().getX(),
                        event.getVelocity().getY(),
                        event.getVelocity().getZ(),
                        // Paper end - BlockDispenseEvent
        """);
        source.replace("ShootProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", """
                    // Paper start - BlockDispenseEvent
                    delayedProjectile.projectile().projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource(source.blockEntity());
                    delayedProjectile.spawn();
                    if (shrink) dispensed.shrink(1);
                    // Paper end - BlockDispenseEvent
        """);
    }
}
