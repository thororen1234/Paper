package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MinecartItem/useOn(UseOnContext)/call addFreshEntity", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(context, cart).isCancelled()) {
                        if (context.getPlayer() != null) context.getPlayer().containerMenu.forceHeldSlot(context.getHand()); // Paper - Fix inventory desync
                        return InteractionResult.FAIL;
                    }
                    // CraftBukkit end
                    if (!serverLevel.addFreshEntity(cart)) return InteractionResult.PASS; // CraftBukkit
        """);
    }
}
