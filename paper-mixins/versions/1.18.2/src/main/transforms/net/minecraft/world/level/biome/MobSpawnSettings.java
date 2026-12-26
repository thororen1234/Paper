package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MobSpawnSettings/Builder", "after MobSpawnSettings/Builder/call of", """
                // Paper start - keep track of data in a pair set to give O(1) contains calls - we have to hook removals incase plugins mess with it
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
                private final Map<MobCategory, List<MobSpawnSettings.SpawnerData>> spawners = (Map) Stream.of(MobCategory.values()).collect(Maps.toImmutableEnumMap((mobCategory) -> {
        """);
        source.replace("MobSpawnSettings/Builder/call newArrayList", """
                    return new MobList(); // Use MobList instead of ArrayList
        """);
        source.insert("after MobSpawnSettings/Builder/spawners", """
                // Paper end
        """);
    }
}
