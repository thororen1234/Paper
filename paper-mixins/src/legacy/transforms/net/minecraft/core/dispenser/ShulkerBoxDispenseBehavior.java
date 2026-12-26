package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/craftItem",
            //?} else {
            /*"after ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/call at", "after ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/craftItem",
            *///?}
            """
                    CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack.copyWithCount(1)); // Paper - single item in event
        """);
        //? if >= 1.21.3 {
        source.replace("ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/call get", """
                        DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/call place",
        //?} else {
        /*source.replace("before ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/call place", "before ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/catch",
        *///?}
            """
                        // Paper start - track changed items in the dispense event
                        this.setSuccess(((BlockItem) item).place(new DirectionalPlaceContext(pointer.level(), blockposition, enumdirection, CraftItemStack.asNMSCopy(event.getItem()), enumdirection1)).consumesAction());
                        if (this.isSuccess()) {
                            stack.shrink(1); // vanilla shrink is in the place function above, manually handle it here
                        }
                        // Paper end - track changed items in the dispense event
        """);
    }
}
