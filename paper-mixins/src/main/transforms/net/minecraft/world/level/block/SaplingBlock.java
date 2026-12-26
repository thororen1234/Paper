package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaplingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SaplingBlock/treeGrower", "    public static org.bukkit.@org.jspecify.annotations.Nullable TreeType treeType; // CraftBukkit\n");
        if (source.version().equals("26.3")) {
            source.replace("SaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < (level.spigotConfig.saplingModifier / (100.0F * 7))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        } else {
            source.replace("SaplingBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call above", """
                    if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < (level.paperConfig().growthModifiers.sapling / (100.0F * 7))) { // Spigot - SPIGOT-7159: Better modifier resolution
            """);
        }
        source.replace("SaplingBlock/advanceTree(ServerLevel, BlockPos, BlockState, RandomSource)/call growTree", """
                    // CraftBukkit start
                    if (level.captureTreeGeneration) {
                        this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
                    } else {
                        level.captureTreeGeneration = true;
                        java.util.List<org.bukkit.craftbukkit.block.CraftBlockState> capturedBlockStates;
                        org.bukkit.TreeType treeType;
                        try {
                            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
                        } finally {
                            level.captureTreeGeneration = false;

                            capturedBlockStates = new java.util.ArrayList<>(level.capturedBlockStates.values());
                            level.capturedBlockStates.clear();

                            treeType = SaplingBlock.treeType;
                            SaplingBlock.treeType = null;
                        }
                        if (!capturedBlockStates.isEmpty()) {
                            org.bukkit.Location location = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level);
                            org.bukkit.event.world.StructureGrowEvent event = null;
                            if (treeType != null) {
                                event = new org.bukkit.event.world.StructureGrowEvent(location, treeType, false, null, (java.util.List<org.bukkit.block.BlockState>) (java.util.List<? extends org.bukkit.block.BlockState>) capturedBlockStates);
                                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                            }
                            if (event == null || !event.isCancelled()) {
                                for (org.bukkit.craftbukkit.block.CraftBlockState snapshot : capturedBlockStates) {
                                    snapshot.place(snapshot.getFlags());
                                    level.checkCapturedTreeStateForObserverNotify(pos, snapshot); // Paper - notify observers even if grow failed
                                }
                            }
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
