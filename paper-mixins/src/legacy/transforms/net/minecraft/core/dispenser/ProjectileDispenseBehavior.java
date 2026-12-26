package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProjectileDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/iposition", "after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/iprojectile", """
                // Paper - move down
        """);
        source.replace("before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/itemstack1", "before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call at", """
                ItemStack itemstack1 = stack.copyWithCount(1); // Paper
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call isCancelled", "before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/return [1/3]", """
                    // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", """
                boolean shrink = true; // Paper
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", "after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call grow [2/2]", """
                    shrink = false; // Paper - shrink below
        """);
        source.insert("before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call getX", """
                Projectile iprojectile = this.projectileItem.asProjectile(worldserver, iposition, CraftItemStack.unwrap(event.getItem()), enumdirection); // Paper - move from above and track changed items in the dispense event; unwrap is safe here because all uses of the stack make their own copies
        """);
        source.replace("after ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "before ProjectileDispenseBehavior/execute(BlockSource, ItemStack)/return [3/3]", """
                if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
    }
}
