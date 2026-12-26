package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call split", """
                ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call isCancelled", "after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call grow [1/2]", """
                    // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", """
                boolean shrink = true; // Paper
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", "after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call grow [2/2]", """
                    shrink = false; // Paper - shrink below
        """);
        source.replace("ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call get", """
                    DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call getX", """
                    Projectile iprojectile = Projectile.spawnProjectileUsingShoot(this.projectileItem.asProjectile(worldserver, iposition, CraftItemStack.unwrap(event.getItem()), enumdirection), worldserver, itemstack1, event.getVelocity().getX(), event.getVelocity().getY(), event.getVelocity().getZ(), this.dispenseConfig.power(), this.dispenseConfig.uncertainty()); // Paper - track changed items in the dispense event; unwrap is safe here because all uses of the stack make their own copies
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/if [5/5]", "before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/return [3/3]", """
                if (shrink) stack.shrink(1); // Paper - actually handle here
                // CraftBukkit end
        """);
    }
}
