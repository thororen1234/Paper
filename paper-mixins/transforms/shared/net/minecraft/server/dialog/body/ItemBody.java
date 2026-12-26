package io.papermc.paper.transforms.net.minecraft.server.dialog.body;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBody implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemBody/call intRange [1/2]", "after ItemBody/call intRange [2/2]", """
                        ExtraCodecs.intRange(1, 256).optionalFieldOf("width", 16).forGetter(ItemBody::width), // Paper - diff on change - update builder defaults/limits
                        ExtraCodecs.intRange(1, 256).optionalFieldOf("height", 16).forGetter(ItemBody::height) // Paper - diff on change - update builder defaults/limits
        """);
    }
}
