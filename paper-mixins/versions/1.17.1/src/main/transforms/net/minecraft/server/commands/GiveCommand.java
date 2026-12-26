package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GiveCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GiveCommand/giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)/itemEntity2", """
                                ItemEntity itemEntity2 = serverPlayer.drop(itemStack, false, false, true); // Paper - Fix duplicating /give items on item drop cancel
        """);
    }
}
