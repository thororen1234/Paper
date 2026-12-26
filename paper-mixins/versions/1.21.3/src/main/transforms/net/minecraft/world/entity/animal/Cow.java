package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Cow/mobInteract(Player, InteractionHand)/access PASS", """
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
    }
}
