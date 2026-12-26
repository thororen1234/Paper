package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArmorItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ArmorItem/anonymous/execute(BlockSource, ItemStack)/block", "tail ArmorItem/anonymous/execute(BlockSource, ItemStack)", """
                    return ArmorItem.dispenseArmor(pointer, stack, this) ? stack : super.execute(pointer, stack); // Paper - fix possible StackOverflowError
        """);
        source.insert("before ArmorItem/dispenseArmor(BlockSource, ItemStack)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("head ArmorItem/dispenseArmor(BlockSource, ItemStack)", """
                // Paper start
                return dispenseArmor(pointer, armor, null);
            }
            public static boolean dispenseArmor(BlockSource pointer, ItemStack armor, @javax.annotation.Nullable DispenseItemBehavior currentBehavior) {
                // Paper end
        """);
        source.replace("ArmorItem/dispenseArmor(BlockSource, ItemStack)/itemstack1", """
                    ItemStack itemstack1 = armor.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call isCancelled", "before ArmorItem/dispenseArmor(BlockSource, ItemStack)/return [2/4]", """
                        // armor.grow(1); // Paper - shrink below
        """);
        source.insert("before ArmorItem/dispenseArmor(BlockSource, ItemStack)/call equals", """
                    boolean shrink = true; // Paper
        """);
        source.replace("after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call equals", "after ArmorItem/dispenseArmor(BlockSource, ItemStack)/call grow [2/2]", """
                        shrink = false; // Paper - shrink below
        """);
        source.replace("ArmorItem/dispenseArmor(BlockSource, ItemStack)/not_equal_to", """
                        if (idispensebehavior != DispenseItemBehavior.NOOP && (currentBehavior == null || idispensebehavior != currentBehavior)) { // Paper - fix possible StackOverflowError
        """);
        source.insert("before ArmorItem/dispenseArmor(BlockSource, ItemStack)/return [4/4]", """
                    if (shrink) armor.shrink(1); // Paper
        """);
    }
}
