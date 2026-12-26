package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setPortalCooldown", """
                            entity.fromNetherPortal = true; // Paper - Add option to nerf pigmen from nether portals
                            if (world.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false; // Paper - Add option to nerf pigmen from nether portals
        """);
        source.insert("after NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
    }
}
