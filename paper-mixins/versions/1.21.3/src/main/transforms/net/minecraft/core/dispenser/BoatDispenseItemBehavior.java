package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call split", """
                ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink at end and single item in event
        """);
        source.replace("after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call isCancelled", "after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call grow [1/3]", """
                    // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call equals", """
                boolean shrink = true; // Paper
        """);
        source.replace("after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call equals", "after BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call grow [2/3]", """
                    shrink = false; // Paper - shrink below
        """);
        source.replace("BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call get", """
                    DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("before BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/call addFreshEntity", "tail BoatDispenseItemBehavior/execute(BlockSource, ItemStack)/block [9/9]", """
                    if (worldserver.addFreshEntity(abstractboat) && shrink) stack.shrink(1); // Paper - if entity add was successful and supposed to shrink
        """);
    }
}
