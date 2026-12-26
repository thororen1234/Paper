package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import net.minecraft.core.BlockPosition;
        """);
        source.replace("before IHopper/getWorld()", "head IHopper/getWorld()", """
            //@Nullable // Paper - it's annoying
        """);
        source.insert("after IHopper/getWorld()", """
            default BlockPosition getBlockPosition() { return new BlockPosition(getX(), getY(), getZ()); } // Paper
        """);
        source.replace("tail IHopper/x()", "head IHopper/x()", """
            double x(); default double getX() { return this.x(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/z()", "head IHopper/z()", """
            double z(); default double getY() { return this.z(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/A()", "tail IHopper", """
            double A(); default double getZ() { return this.A(); } // Paper - OBFHELPER
        """);
    }
}
