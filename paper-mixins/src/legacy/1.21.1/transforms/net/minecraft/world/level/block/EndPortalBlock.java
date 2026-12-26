package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/boolean_literal",
            //?} else {
            /*"after EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/event", """
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.ENDER); // Paper - add portal type
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/use event",
            //?} else {
            /*"after EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/call callEvent",
            *///?}
            """
                    if (event.isCancelled()) return; // Paper - make cancellable
        """);
        source.insert("before EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/access seenCredits", """
                        if (world.paperConfig().misc.disableEndCredits) entityplayer.seenCredits = true; // Paper - Option to disable end credits
        """);
        source.replace("head EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/block [2/8]", "tail EndPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/block [2/8]", """
                    return null; // Paper - keep previous behavior of not firing PlayerTeleportEvent if the target world doesn't exist
        """);
    }
}
