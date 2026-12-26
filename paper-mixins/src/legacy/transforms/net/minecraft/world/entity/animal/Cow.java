package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Cow/mobInteract(Player, InteractionHand)/call isCancelled", """
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
    }
}
