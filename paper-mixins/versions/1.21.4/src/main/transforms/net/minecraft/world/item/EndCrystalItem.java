package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCrystalItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EndCrystalItem/useOn(UseOnContext)/blockPos", """
                    BlockPos blockPos = clickedPos.above(); final BlockPos aboveBlockPosition = blockPos; // Paper - OBFHELPER
        """);
        source.insert("before EndCrystalItem/useOn(UseOnContext)/call addFreshEntity", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(context, endCrystal).isCancelled()) {
                                    if (context.getPlayer() != null) context.getPlayer().containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
                                    return InteractionResult.FAIL;
                                }
                                // CraftBukkit end
        """);
        source.replace("EndCrystalItem/useOn(UseOnContext)/call tryRespawn", """
                                    dragonFight.tryRespawn(aboveBlockPosition); // Paper - Perf: Do crystal-portal proximity check before entity lookup
        """);
    }
}
