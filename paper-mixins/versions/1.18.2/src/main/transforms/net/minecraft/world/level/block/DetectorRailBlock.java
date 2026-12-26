package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DetectorRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DetectorRailBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper
        """);
        source.insert("before DetectorRailBlock/checkPressed(Level, BlockPos, BlockState)/flag", """
                    if (state.getBlock() != this) { return; } // Paper - not our block, don't do anything
        """);
    }
}
