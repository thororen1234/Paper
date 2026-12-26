package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FarmBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FarmBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                if (moistureValue > 0 && level.paperConfig().tickRates.wetFarmland != 1 && (level.paperConfig().tickRates.wetFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.wetFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
                if (moistureValue == 0 && level.paperConfig().tickRates.dryFarmland != 1 && (level.paperConfig().tickRates.dryFarmland < 1 || (net.minecraft.server.MinecraftServer.currentTick + pos.hashCode()) % level.paperConfig().tickRates.dryFarmland != 0)) { return; } // Paper - Configurable random tick rates for blocks
        """);
        source.replace("FarmBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/minus", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(level, pos, state.setValue(FarmBlock.MOISTURE, moistureValue - 1), 2); // CraftBukkit
        """);
        source.replace("after FarmBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/less_than", "tail FarmBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/block [5/5]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleMoistureChangeEvent(level, pos, state.setValue(FarmBlock.MOISTURE, 7), 2); // CraftBukkit
        """);
        source.insert("before FarmBlock/fallOn(Level, BlockState, BlockPos, Entity, float)/if", """
                super.fallOn(level, state, pos, entity, fallDistance); // CraftBukkit - moved here as game rules / events shouldn't affect fall damage.
        """);
        source.insert("before FarmBlock/fallOn(Level, BlockState, BlockPos, Entity, float)/use turnToDirt", """
                        // CraftBukkit start - Interact soil
                        org.bukkit.event.Cancellable cancellable;
                        if (entity instanceof Player) {
                            cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        } else {
                            cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                            level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                        }

                        if (cancellable.isCancelled()) {
                            return;
                        }

                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, Blocks.DIRT.defaultBlockState())) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before FarmBlock/fallOn(Level, BlockState, BlockPos, Entity, float)/use super", "tail FarmBlock/fallOn(Level, BlockState, BlockPos, Entity, float)", """
                // super.fallOn(level, state, pos, entity, fallDistance); // CraftBukkit - moved up
        """);
        source.insert("head FarmBlock/turnToDirt(Entity, BlockState, Level, BlockPos)", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.DIRT.defaultBlockState()).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("head FarmBlock/isNearWater(LevelReader, BlockPos)", "tail FarmBlock/isNearWater(LevelReader, BlockPos)/block [3/3]", """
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
        """);
        source.insert("tail FarmBlock/isNearWater(LevelReader, BlockPos)", """
                // Paper end - Perf: remove abstract block iteration
        """);
    }
}
