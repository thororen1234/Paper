package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MapIcon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MapIcon/Type/a(byte)", "tail MapIcon/Type/a(byte)", """
                    return b0 >= 0 && b0 < values().length ? values()[b0] : MapIcon.Type.PLAYER; // CraftBukkit
        """);
    }
}
