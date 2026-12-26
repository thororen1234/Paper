package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemRecord implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemRecord/a(ItemActionContext)/use GeneratorAccess", """
                        if (true) return EnumInteractionResult.SUCCESS; // CraftBukkit - handled in ItemStack
        """);
    }
}
