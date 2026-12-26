package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseContainerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundEvents", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("after BaseContainerBlockEntity/load(CompoundTag)/int_literal", "after BaseContainerBlockEntity/load(CompoundTag)/call fromJson", """
                    this.name = MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
    }
}
