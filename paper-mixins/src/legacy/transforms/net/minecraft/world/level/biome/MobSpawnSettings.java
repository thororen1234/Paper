package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MobSpawnSettings/Builder", """
                // Paper start - Perf: keep track of data in a pair set to give O(1) contains calls - we have to hook removals incase plugins mess with it
                public static class MobList extends java.util.ArrayList<MobSpawnSettings.SpawnerData> {
                    java.util.Set<MobSpawnSettings.SpawnerData> biomes = new java.util.HashSet<>();

                    @Override
                    public boolean contains(Object o) {
                        return biomes.contains(o);
                    }

                    @Override
                    public boolean add(MobSpawnSettings.SpawnerData BiomeSettingsMobs) {
                        biomes.add(BiomeSettingsMobs);
                        return super.add(BiomeSettingsMobs);
                    }

                    @Override
                    public MobSpawnSettings.SpawnerData remove(int index) {
                        MobSpawnSettings.SpawnerData removed = super.remove(index);
                        if (removed != null) {
                            biomes.remove(removed);
                        }
                        return removed;
                    }

                    @Override
                    public void clear() {
                        biomes.clear();
                        super.clear();
                    }
                }
                // use toImmutableEnumMap collector
        """);
        source.replace(
            //? if >= 1.21.4 {
            "MobSpawnSettings/Builder/key",
            //?} else if >= 1.21.3 {
            /*"before MobSpawnSettings/Builder/type_cast", "after MobSpawnSettings/Builder/spawners",
            *///?} else {
            /*"after MobSpawnSettings/Builder/call of", "after MobSpawnSettings/Builder/spawners",
            *///?}
            """
                    .collect(Maps.toImmutableEnumMap(mobCategory -> (MobCategory)mobCategory, mobCategory -> new MobList())); // Use MobList instead of ArrayList
                // Paper end - Perf: keep track of data in a pair set to give O(1) contains calls
        """);
    }
}
