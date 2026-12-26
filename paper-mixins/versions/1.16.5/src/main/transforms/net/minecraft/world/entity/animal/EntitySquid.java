package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySquid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.replace("after EntitySquid/<init>(EntityTypes<? extends EntitySquid>, World)/call super", "before EntitySquid/<init>(EntityTypes<? extends EntitySquid>, World)/plus", """
                //this.random.setSeed((long) this.getId()); // Paper
        """);
        source.replace("head EntitySquid/b(EntityTypes<EntitySquid>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)", "tail EntitySquid/b(EntityTypes<EntitySquid>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)", """
                final double maxHeight = generatoraccess.getMinecraftWorld().paperConfig.squidMaxSpawnHeight > 0 ? generatoraccess.getMinecraftWorld().paperConfig.squidMaxSpawnHeight : generatoraccess.getSeaLevel(); // Paper
                return blockposition.getY() > generatoraccess.getMinecraftWorld().spigotConfig.squidSpawnRangeMin && blockposition.getY() < maxHeight; // Spigot // Paper
        """);
    }
}
