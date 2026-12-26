package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PotionItem/useOn(UseOnContext)/access GENERIC_SPLASH", """
                    // Paper start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, clickedPos, Blocks.MUD.defaultBlockState())) {
                        player.containerMenu.sendAllDataToRemote();
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
    }
}
