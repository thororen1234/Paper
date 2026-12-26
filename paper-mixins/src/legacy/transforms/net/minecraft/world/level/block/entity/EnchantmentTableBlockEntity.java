package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentTableBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnchantmentTableBlockEntity/load(CompoundTag)/int_literal", "after EnchantmentTableBlockEntity/load(CompoundTag)/assignment",
        //? if >= 1.19.4 {
            """
                    this.name = io.papermc.paper.util.MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
        //?} else {
        /*    """
                    this.name = net.minecraft.server.MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
        *///?}
    }
}
