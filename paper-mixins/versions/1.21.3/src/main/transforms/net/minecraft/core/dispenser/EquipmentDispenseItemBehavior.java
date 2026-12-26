package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipmentDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EquipmentDispenseItemBehavior/execute(BlockSource, ItemStack)/block", "tail EquipmentDispenseItemBehavior/execute(BlockSource, ItemStack)", """
                return EquipmentDispenseItemBehavior.dispenseEquipment(pointer, stack, this) ? stack : super.execute(pointer, stack); // Paper - fix possible StackOverflowError
        """);
        source.replace("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/stack", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
            public static boolean dispenseEquipment(BlockSource pointer, ItemStack armor) {
                // Paper start
                return dispenseEquipment(pointer, armor, null);
            }
            public static boolean dispenseEquipment(BlockSource pointer, ItemStack stack, @javax.annotation.Nullable DispenseItemBehavior currentBehavior) {
        """);
        source.replace("EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call split", """
                    ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call isCancelled", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call grow [1/2]", """
                        // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call equals", """
                    boolean shrink = true; // Paper
        """);
        source.replace("after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call equals", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call grow [2/2]", """
                        shrink = false; // Paper - shrink below
        """);
        source.replace("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call get", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/access NOOP", """
                        DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
                        if (idispensebehavior != DispenseItemBehavior.NOOP && (currentBehavior == null || idispensebehavior != currentBehavior)) { // Paper - fix possible StackOverflowError
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/return [5/5]", """
                    if (shrink) stack.shrink(1); // Paper - shrink here
        """);
    }
}
