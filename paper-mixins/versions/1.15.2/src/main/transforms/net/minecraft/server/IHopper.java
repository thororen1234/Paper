package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before IHopper/getWorld()", "head IHopper/getWorld()", """
            //@Nullable // Paper - it's annoying
        """);
        source.insert("after IHopper/getWorld()", """
            default BlockPosition getBlockPosition() { return new BlockPosition(getX(), getY(), getZ()); } // Paper
        """);
        source.replace("tail IHopper/z()", "head IHopper/z()", """
            double z();default double getX() { return z(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/A()", "head IHopper/A()", """
            double A();default double getY() { return A(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/B()", "tail IHopper", """
            double B();default double getZ() { return B(); } // Paper - OBFHELPER
        """);
    }
}
