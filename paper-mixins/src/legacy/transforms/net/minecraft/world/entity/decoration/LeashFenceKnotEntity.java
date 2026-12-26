package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeashFenceKnotEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeashFenceKnotEntity/interact(Player, InteractionHand)/if [8/11]", """
                                    boolean dropLeash = !player.hasInfiniteMaterials();
        """);
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand)/call callPlayerUnleashEntityEvent", """
                                        // Paper start - Expand EntityUnleashEvent
                                        org.bukkit.event.player.PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(leashed, player, hand, dropLeash);
                                        dropLeash = event.isDropLeash();
                                        if (event.isCancelled()) {
                                            // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand)/call dropLeash", """
                                    leashable1.dropLeash(true, dropLeash); // false -> survival mode boolean // Paper - Expand EntityUnleashEvent
        """);
    }
}
