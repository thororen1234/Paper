package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChiseledBookShelfBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChiseledBookShelfBlockEntity/setItem(int, ItemStack)/if", "after ChiseledBookShelfBlockEntity/setItem(int, ItemStack)/call is", """
                if (stack.isEmpty() || stack.is(ItemTags.BOOKSHELF_BOOKS)) { // Paper
        """);
    }
}
