package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.4 {
            "before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/itemstack1", "before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call at",
            //?} else {
            /*"BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/itemstack1",
            *///?}
            """
                ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call isCancelled", "before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/return [2/4]", """
                    // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call equals", """
                boolean shrink = true; // Paper
        """);
        source.replace("after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call equals", "after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call grow [2/3]", """
                    shrink = false; // Paper - shrink below
        """);
        source.replace("after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call toYRot", "before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/return [4/4]", """
                if (worldserver.addFreshEntity((Entity) object) && shrink) stack.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
