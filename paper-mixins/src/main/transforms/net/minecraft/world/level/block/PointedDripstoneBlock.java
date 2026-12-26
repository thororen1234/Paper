package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PointedDripstoneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("PointedDripstoneBlock/fallOn(Level, BlockState, BlockPos, Entity, double)/call stalagmite", """
                        entity.causeFallDamage(fallDistance + 2.5, 2.0F, level.damageSources().stalagmite().eventBlockDamager(level, pos)); // CraftBukkit
            """);
            source.replace("PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate", """
                                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, fluidInfo.get().pos, newState, Block.UPDATE_ALL)) { // Paper - Call BlockFormEvent
            """);
            source.insert("before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/block [11/12]", """
                                            } // Paper - Call BlockFormEvent
            """);
        } else {
            source.replace("PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate", """
                                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level, fluidInfo.pos, newState, Block.UPDATE_ALL)) { // Paper - Call BlockFormEvent
            """);
            source.insert("before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/block [10/11]", """
                                                    } // Paper - Call BlockFormEvent
            """);
        }
    }
}
