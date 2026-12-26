package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BannerBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access game", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("after BannerBlockEntity/load(CompoundTag)/call contains", "after BannerBlockEntity/load(CompoundTag)/call fromJson", """
                    this.name = MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
    }
}
