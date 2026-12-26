package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
        source.replace("after EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/if [2/3]", "tail EndPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/block [2/4]", """

                    // Paper start - move all of this logic into portal tick
                    entity.portalWorld = ((ServerLevel)world);
                    entity.portalBlock = pos.immutable();
                    // Paper end - move all of this logic into portal tick
        """);
    }
}
