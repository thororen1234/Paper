package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head DefaultDispenseItemBehavior", """
            private Direction enumdirection; // Paper - cache facing direction
        """);
        source.insert("head DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/block", """
                enumdirection = pointer.state().getValue(DispenserBlock.FACING); // Paper - cache facing direction
        """);
        source.replace("DefaultDispenseItemBehavior/dispense(BlockSource, ItemStack)/type_cast", """
                this.playAnimation(pointer, enumdirection); // Paper - cache facing direction
        """);
        source.replace("head DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)", "after DefaultDispenseItemBehavior/execute(BlockSource, ItemStack)/type_cast", """
                // Paper - cached enum direction
        """);
        source.replace("DefaultDispenseItemBehavior/spawnItem(Level, ItemStack, int, Direction, BlockSource, boolean)/call get", """
                    DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(sourceblock, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
    }
}
