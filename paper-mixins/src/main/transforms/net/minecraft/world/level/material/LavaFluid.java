package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LavaFluid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LavaFluid/randomTick(ServerLevel, BlockPos, FluidState, RandomSource)/call hasFlammableNeighbours", """
                                    // CraftBukkit start - Prevent lava putting something on fire
                                    if (!level.getBlockState(testPos).is(Blocks.FIRE)) {
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, testPos, pos).isCancelled()) {
                                            continue;
                                        }
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after LavaFluid/randomTick(ServerLevel, BlockPos, FluidState, RandomSource)/call isFlammable", """
                                // CraftBukkit start - Prevent lava putting something on fire
                                BlockPos up = testPos.above();
                                if (!level.getBlockState(up).is(Blocks.FIRE)) {
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(level, up, pos).isCancelled()) {
                                        continue;
                                    }
                                }
                                // CraftBukkit end - Prevent lava putting something on fire
        """);
        source.insert("before LavaFluid/entityInside(Level, BlockPos, Entity, InsideBlockEffectApplier)/access CLEAR_FREEZE", """
                BlockPos savedPos = pos.immutable(); // Paper - track lava contact
        """);
        source.replace("LavaFluid/entityInside(Level, BlockPos, Entity, InsideBlockEffectApplier)/call runAfter", """
                effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, ignitedEntity -> ignitedEntity.lavaHurt(savedPos)); // Paper - track lava contact
        """);
        source.replace("LavaFluid/spreadTo(LevelAccessor, BlockPos, BlockState, Direction, FluidState)/call setBlockAndUpdate", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(level.getMinecraftWorld(), pos, Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL)) {
                                return;
                            }
                            // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("LavaFluid/getExplosionResistance()/float_literal", """
                    return Blocks.LAVA.getExplosionResistance(); // Paper - Get explosion resistance from actual block
            """);
        }
    }
}
