package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityVindicator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityVindicator/b", """
            private boolean b; public boolean isJohnny() { return b; } public void setJohnny(boolean johnny) { b = johnny; } // Paper - OBFHELPER
        """);
    }
}
