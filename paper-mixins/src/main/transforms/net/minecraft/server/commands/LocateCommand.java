package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LocateCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LocateCommand/dist(int, int, int, int)/call sqrt", "        return (float) Math.hypot(dx, dz); // Paper - Fix MC-177381\n");
    }
}
