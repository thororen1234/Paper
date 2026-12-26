package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [1/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [2/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [3/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [1/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [3/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [4/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [2/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/try", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/type_cast [5/85]", """

                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [2/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [10/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [5/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [7/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [11/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [4/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/141]", "tail DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [14/141]", """
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [3/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [1/3]", """
                            ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [21/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [10/68]", """
                                // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [14/95]", """
                            boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [22/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [6/14]", """
                                shrink = false; // Paper - shrink below
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call equipSaddle", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [4/25]", """
                            ((Saddleable) list.get(0)).equipSaddle(SoundSource.BLOCKS, CraftItemStack.asNMSCopy(event.getItem())); // Paper - Fix saddles losing nbt data - MC-191591
                            if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [4/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [2/3]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [30/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [16/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [19/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [31/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [8/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set [1/2]", """
                        if (shrink) stack.shrink(1); // Paper - shrink here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/152]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/world [3/3]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [38/141]", """
                            // stack.grow(1); // Paper - shrink below (this was actually missing and should be here, added it commented out just for less confusion)
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [24/95]", """
                        boolean shrink = true; // Paper
        """);
        source.insert("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [39/141]", """
                            shrink = false; // Paper - shrink below (this was actually missing and should be here, added it commented out just for less confusion)
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call set [2/2]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/boolean_literal [6/25]", """
                        // CraftBukkit end

                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [6/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [47/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [43/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [24/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [28/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [44/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [10/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/entityfireworks", """
                        FireworkRocketEntity entityfireworks = new FireworkRocketEntity(pointer.getLevel(), itemstack1, pointer.x(), pointer.y(), pointer.x(), true); // Paper - GH-2871 - fix last firework in stack having no effects when dispensed
                        entityfireworks.projectileSource = new org.bukkit.craftbukkit.projectiles.CraftBlockProjectileSource(pointer.getEntity()); // Paper - track projectile source for fireworks
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getLevel [13/25]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [26/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [7/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [53/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [48/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [27/68]", """
                            // stack.grow(1); // Paper - shrink at end
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [32/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [49/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [12/14]", """
                            shrink = false; // Paper - shrink at end
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call addFreshEntity [2/3]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [29/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
                        // CraftBukkit end
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [60/152]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [8/15]", """
                            CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [58/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [41/95]", """
                                stack = new ItemStack(item); // Paper - clear tag
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getX [11/25]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [9/15]", """
                                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getX [13/25]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [10/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [95/152]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [11/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/itemstack1 [9/9]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [107/152]", """
                        ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [98/141]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [46/68]", """
                            // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/if [70/95]", """
                        boolean shrink = true; // Paper
        """);
        source.replace("head DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/block [99/141]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call grow [14/14]", """
                            shrink = false; // Paper - shrink below
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/type_cast [63/85]", "before DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/return [48/68]", """
                        if (shrink) stack.shrink(1); // Paper - actually handle here
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getX [19/25]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [13/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getX [21/25]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [14/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        source.replace("after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/call getX [23/25]", "after DispenseItemBehavior/bootStrap()/anonymous/execute(BlockSource, ItemStack)/craftItem [15/15]", """
                        CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - only single item in event
        """);
    }
}
