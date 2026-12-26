package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecordItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecordItem/useOn(UseOnContext)/boolean_literal", "before RecordItem/useOn(UseOnContext)/entityhuman", """
                        if (true) return InteractionResult.sidedSuccess(world.isClientSide); // CraftBukkit - handled in ItemStack // Paper - fix duplicate animate packet
        """);
    }
}
