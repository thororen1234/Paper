package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeashFenceKnotEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand)/call callPlayerUnleashEntityEvent", """
                                    // Paper start - drop leash variable
                                    org.bukkit.event.player.PlayerUnleashEntityEvent event = CraftEventFactory.callPlayerUnleashEntityEvent(entityinsentient1, player, hand, !player.getAbilities().instabuild);
                                    if (event.isCancelled()) {
                                        // Paper end
        """);
        source.replace("LeashFenceKnotEntity/interact(Player, InteractionHand)/call dropLeash", """
                                    entityinsentient1.dropLeash(true, event.isDropLeash()); // false -> survival mode boolean // Paper - drop leash variable
        """);
    }
}
