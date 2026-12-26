package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractProjectileDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.20.4 {
        source.replace("after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call state", "after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/iprojectile", """
                // Paper - move down
        """);
        source.replace("before AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/itemstack1", "before AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call at",
        //?} else {
        /*source.replace("AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/itemstack1",
        *///?}
            """
                ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call isCancelled", "before AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/return [1/3]", """
                    // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", """
                boolean shrink = true; // Paper
        """);
        source.replace("after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call equals", "after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call grow [2/2]", """
                    shrink = false; // Paper - shrink below
        """);
        //? if >= 1.20.4 {
        source.insert("after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/if [3/4]", """
                Projectile iprojectile = this.getProjectile(worldserver, iposition, CraftItemStack.asNMSCopy(event.getItem())); // Paper - move from above and track changed items in the dispense event
        """);
        //?}
        source.replace("after AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "before AbstractProjectileDispenseBehavior/execute(BlockSource, ItemStack)/return [3/3]", """
                if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
    }
}
