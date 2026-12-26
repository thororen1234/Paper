package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PotionItem/useOn(UseOnContext)/access GENERIC_SPLASH", """
                    // Paper start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, Blocks.MUD.defaultBlockState())) {
                        if (itemStack.getCount() > 1 || player.hasInfiniteMaterials()) {
                            player.containerMenu.sendAllDataToRemote();
                        } else {
                            player.containerMenu.forceHeldSlot(context.getHand());
                        }
                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
        if (source.version().equals("26.3")) {
            source.replace("PotionItem/useOn(UseOnContext)/call getHand", "            itemStack.consume(1, player); // Paper\n");
        }
    }
}
