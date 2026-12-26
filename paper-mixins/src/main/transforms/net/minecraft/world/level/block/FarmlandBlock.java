package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FarmlandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FarmlandBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                if (moisture > 0 && level.paperConfig().tickRates.wetFarmland != 1 && (level.paperConfig().tickRates.wetFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.wetFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
                if (moisture == 0 && level.paperConfig().tickRates.dryFarmland != 1 && (level.paperConfig().tickRates.dryFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.dryFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
        """);
        source.replace("FarmlandBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/minus", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(level, pos, state.setValue(MOISTURE, moisture - 1), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.replace("FarmlandBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock [2/2]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(level, pos, state.setValue(MOISTURE, 7), Block.UPDATE_CLIENTS); // CraftBukkit
        """);
        source.insert("before FarmlandBlock/fallOn(Level, BlockState, BlockPos, Entity, double)/call nextFloat", """
                super.fallOn(level, state, pos, entity, fallDistance); // CraftBukkit - moved here as game rules / events shouldn't affect fall damage.
        """);
        source.insert("before FarmlandBlock/fallOn(Level, BlockState, BlockPos, Entity, double)/call turnToBaseBlock", """
                        // CraftBukkit start - Interact soil
                        org.bukkit.event.Cancellable cancellable;
                        if (entity instanceof Player) {
                            cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        } else {
                            cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                            level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                        }

                        if (cancellable.isCancelled()) {
                            return;
                        }

                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, this.baseBlock.defaultBlockState())) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("FarmlandBlock/fallOn(Level, BlockState, BlockPos, Entity, double)/call fallOn", """
                // super.fallOn(level, state, pos, entity, fallDistance); // CraftBukkit - moved up
        """);
        source.insert("before FarmlandBlock/turnToBaseBlock(Entity, BlockState, Level, BlockPos)/call pushEntitiesUp", """
                // CraftBukkit start
                if (sourceEntity == null && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, this.baseBlock.defaultBlockState()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("FarmlandBlock/isNearWater(LevelReader, BlockPos)/call is", """
                // Paper start - Perf: remove abstract block iteration
                int xOff = pos.getX();
                int yOff = pos.getY();
                int zOff = pos.getZ();
                for (int dz = -4; dz <= 4; ++dz) {
                    int z = dz + zOff;
                    for (int dx = -4; dx <= 4; ++dx) {
                        int x = xOff + dx;
                        for (int dy = 0; dy <= 1; ++dy) {
                            int y = dy + yOff;
                            net.minecraft.world.level.chunk.LevelChunk chunk = (net.minecraft.world.level.chunk.LevelChunk)level.getChunk(x >> 4, z >> 4);
                            net.minecraft.world.level.material.FluidState fluid = chunk.getBlockStateFinal(x, y, z).getFluidState();
                            if (fluid.is(FluidTags.WATER)) {
                                return true;
                            }
                        }
                    }
                }

                return false;
                // Paper end - Perf: remove abstract block iteration
        """);
    }
}
