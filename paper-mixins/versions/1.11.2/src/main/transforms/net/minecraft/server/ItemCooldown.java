package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCooldown implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemCooldown/a", "after ItemCooldown/b", """
            public final Map<Item, ItemCooldown.Info> a = Maps.newHashMap(); // PAIL: private->public
            public int b; // PAIL: currentTick, private->public
        """);
        source.replace("before ItemCooldown/Info", "head ItemCooldown/Info", """
            public class Info { // PAIL: private->public
        """);
        source.replace("after ItemCooldown/Info/a", "after ItemCooldown/Info/b", """
                public final int b; // PAIL: endTick, private->public
        """);
    }
}
