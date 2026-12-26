package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetContainerContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SetContainerContents/run(ItemStack, LootContext)/choice", "after SetContainerContents/run(ItemStack, LootContext)/member_reference",
        //? if >= 1.19.4 {
            """
                            choice.createItemStack(LootTable.createStackSplitter(context, nonNullList::add, context.getLevel()), context); // Paper - preserve overstacked items
        """);
        //?} else {
        /*    """
                            choice.createItemStack(LootTable.createStackSplitter(nonNullList::add, context.getLevel()), context); // Paper - preserve overstacked items
        """);
        *///?}
    }
}
