package io.papermc.paper.transforms.net.minecraft.world.level.block.piston;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntityPiston/f()", """

            public final boolean isHead() { return this.h(); } // Paper - OBFHELPER
        """);
        source.replace("after TileEntityPiston/a(EnumDirection, Entity, double, EnumDirection)/multiply", "tail TileEntityPiston/a(EnumDirection, Entity, double, EnumDirection)", """
                TileEntityPiston.h.set(null); // Paper - decompile fix
        """);
        source.replace("after TileEntityPiston/tick()/call isAir", "before TileEntityPiston/tick()/call a [2/3]", """
                            this.world.setTypeAndData(this.position, this.a, com.destroystokyo.paper.PaperConfig.allowPistonDuplication ? 84 : (84 | 2)); // Paper - force notify (flag 2), it's possible the set type by the piston block (which doesn't notify) set this block to air
        """);
    }
}
