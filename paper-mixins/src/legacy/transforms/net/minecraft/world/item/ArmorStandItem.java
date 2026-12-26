package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArmorStandItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ArmorStandItem/useOn(UseOnContext)/call isCancelled", """
                                if (context.getPlayer() != null) context.getPlayer().containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
    }
}
