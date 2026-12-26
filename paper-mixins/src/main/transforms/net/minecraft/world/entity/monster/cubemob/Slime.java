package io.papermc.paper.transforms.net.minecraft.world.entity.monster.cubemob;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Slime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call is", """
                    // Paper start - Replace rules for Height in Swamp Biomes
                    final double maxHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.maximum;
                    final double minHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.minimum;
                    // Paper end - Replace rules for Height in Swamp Biomes
                    if (level.getBiome(pos).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS) && pos.getY() > minHeightSwamp && pos.getY() < maxHeightSwamp) { // Paper - Replace rules for Height in Swamp Biomes
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call x", "after Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use slimeChunk", """
                        boolean slimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkPos.x(), chunkPos.z(), worldGenLevel.getSeed(), level.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Paper
                        // Paper start - Replace rules for Height in Slime Chunks
                        final double maxHeightSlimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
                        if (random.nextInt(10) == 0 && slimeChunk && pos.getY() < maxHeightSlimeChunk) {
                        // Paper end - Replace rules for Height in Slime Chunks
            """);
        } else {
            source.replace("before Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call x", "after Slime/checkSlimeSpawnRules(EntityType<Slime>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/use slimeChunk", """
                        boolean slimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || WorldgenRandom.seedSlimeChunk(chunkPos.x(), chunkPos.z(), worldGenLevel.getSeed(), level.getMinecraftWorld().paperConfig().entities.spawning.slimeChunkSeed.or(987234911L)).nextInt(10) == 0; // Paper
                        // Paper start - Replace rules for Height in Slime Chunks
                        final double maxHeightSlimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
                        if (random.nextInt(10) == 0 && slimeChunk && pos.getY() < maxHeightSlimeChunk) {
                        // Paper end - Replace rules for Height in Slime Chunks
            """);
        }
    }
}
