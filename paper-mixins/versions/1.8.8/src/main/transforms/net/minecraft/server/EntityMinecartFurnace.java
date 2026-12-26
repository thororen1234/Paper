package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityMinecartFurnace/s()", "tail EntityMinecartFurnace/s()", """
            public EnumMinecartType s() {
                return EnumMinecartType.FURNACE;
        """);
        source.replace("after EntityMinecartFurnace/a(BlockPosition, IBlockData)/type_cast", "after EntityMinecartFurnace/a(BlockPosition, IBlockData)/if [2/2]", """
                    // PaperSpigot - Don't lose all your velocity on corners
                    // https://bugs.mojang.com/browse/MC-51053?focusedCommentId=223854
                    double d1 = (double) MathHelper.sqrt(this.motX * this.motX + this.motZ * this.motZ);
                    this.a = (motX / d1) * d0;
                    this.b = (motZ / d1) * d0;
                    // PaperSpigot end
        """);
    }
}
