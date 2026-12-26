package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BoatItem/use(Level, Player, InteractionHand)/access ANY", """
                net.minecraft.world.phys.BlockHitResult playerPovHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY); // Paper
        """);
        source.insert("before BoatItem/use(Level, Player, InteractionHand)/boat", """
                        // CraftBukkit start - Boat placement
                        org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, playerPovHitResult.getBlockPos(), playerPovHitResult.getDirection(), itemInHand, false, hand, playerPovHitResult.getLocation());

                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
        source.replace("BoatItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                                    // CraftBukkit start
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(level, playerPovHitResult.getBlockPos(), player.getDirection(), player, boat, hand).isCancelled()) {
                                        return InteractionResult.FAIL;
                                    }

                                    if (!level.addFreshEntity(boat)) {
                                        return InteractionResult.PASS;
                                    }
                                    // CraftBukkit end
        """);
    }
}
