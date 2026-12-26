package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail IHopper/E()", "head IHopper/E()", """
            double E(); default double getX() { return E(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/F()", "head IHopper/F()", """
            double F(); default double getY() { return F(); } // Paper - OBFHELPER
        """);
        source.replace("tail IHopper/G()", "tail IHopper", """
            double G(); default double getZ() { return G(); } // Paper - OBFHELPER
        """);
    }
}
