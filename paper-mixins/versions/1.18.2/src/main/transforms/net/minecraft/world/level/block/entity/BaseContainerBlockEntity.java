package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BaseContainerBlockEntity/load(CompoundTag)/int_literal", "after BaseContainerBlockEntity/load(CompoundTag)/call fromJson", """
                    this.name = net.minecraft.server.MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
    }
}
