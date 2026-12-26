package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BoatItem/use(Level, Player, InteractionHand)/call getPlayerPOVHitResult", """
                net.minecraft.world.phys.BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY); // Paper
        """);
        source.insert("before BoatItem/use(Level, Player, InteractionHand)/call getBoat", """
                    // CraftBukkit start - Boat placement
                    org.bukkit.event.player.PlayerInteractEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK, hitResult.getBlockPos(), hitResult.getDirection(), itemStack, false, hand, hitResult.getLocation());

                    if (event.isCancelled()) {
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
        source.replace("BoatItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(level, hitResult.getBlockPos(), player.getDirection(), player, boat, hand).isCancelled()) {
                            return InteractionResult.FAIL;
                        }

                        if (!level.addFreshEntity(boat)) {
                            return InteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
    }
}
