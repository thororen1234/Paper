package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LavaFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LavaFluid/randomTick(ServerLevel, BlockPos, FluidState, RandomSource)/call hasFlammableNeighbours", """
                                    // CraftBukkit start - Prevent lava putting something on fire
                                    if (level.getBlockState(blockPos).getBlock() != Blocks.FIRE) {
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, blockPos, pos).isCancelled()) {
                                            continue;
                                        }
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after LavaFluid/randomTick(ServerLevel, BlockPos, FluidState, RandomSource)/conditional_and", """
                                // CraftBukkit start - Prevent lava putting something on fire
                                BlockPos up = blockPos1.above();
                                if (level.getBlockState(up).getBlock() != Blocks.FIRE) {
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, up, pos).isCancelled()) {
                                        continue;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.replace("LavaFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/use Blocks", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level.getMinecraftWorld(), pos, Blocks.STONE.defaultBlockState(), 3)) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("head LavaFluid/getExplosionResistance()/block", "tail LavaFluid/getExplosionResistance()", """
                return Blocks.LAVA.getExplosionResistance(); // Paper - Get explosion resistance from actual block
        """);
    }
}
