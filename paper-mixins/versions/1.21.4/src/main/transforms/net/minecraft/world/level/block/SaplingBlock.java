package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaplingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SaplingBlock/treeGrower", """
            public static org.bukkit.TreeType treeType; // CraftBukkit
        """);
        source.replace("before SaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/if", "after SaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/equal_to", """
                if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < (level.spigotConfig.saplingModifier / (100.0f * 7))) { // Spigot - SPIGOT-7159: Better modifier resolution
        """);
        source.replace("SaplingBlock/advanceTree(ServerLevel, BlockPos, BlockState, RandomSource)/use this", """
                    // CraftBukkit start
                    if (level.captureTreeGeneration) {
                        this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
                    } else {
                        level.captureTreeGeneration = true;
                        this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
                        level.captureTreeGeneration = false;
                        if (!level.capturedBlockStates.isEmpty()) {
                            org.bukkit.TreeType treeType = SaplingBlock.treeType;
                            SaplingBlock.treeType = null;
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level.getWorld());
                            java.util.List<org.bukkit.block.BlockState> blocks = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();
                            org.bukkit.event.world.StructureGrowEvent event = null;
                            if (treeType != null) {
                                event = new org.bukkit.event.world.StructureGrowEvent(location, treeType, false, null, blocks);
                                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                            }
                            if (event == null || !event.isCancelled()) {
                                for (org.bukkit.block.BlockState blockstate : blocks) {
                                    org.bukkit.craftbukkit.block.CapturedBlockState.setBlockState(blockstate);
                                    level.checkCapturedTreeStateForObserverNotify(pos, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
                                }
                            }
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
