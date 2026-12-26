package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Cow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before Cow/mobInteract(Player, InteractionHand)/access PASS",
            //?} else {
            /*"after Cow/mobInteract(Player, InteractionHand)/call isCancelled",
            *///?}
            """
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
    }
}
