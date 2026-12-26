package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndGatewayBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity)/boolean_literal",
            //?} else {
            /*"after EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
            *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity)/tileentity", """
                    // Paper start - call EntityPortalEnterEvent
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.END_GATEWAY); // Paper - add portal type
                    if (!event.callEvent()) return;
                    // Paper end - call EntityPortalEnterEvent
        """);
    }
}
