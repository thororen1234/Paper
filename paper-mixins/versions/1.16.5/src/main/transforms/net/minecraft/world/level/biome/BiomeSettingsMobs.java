package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeSettingsMobs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BiomeSettingsMobs/type_cast", """
            // Paper start- decompile error workaround
            private static class bProxy extends BiomeSettingsMobs.b {
                private bProxy(double d0, double d1) {
                    super(d0, d1);
                }
            }
            private static class cProxy extends BiomeSettingsMobs.c {
                public cProxy(EntityTypes<?> entitytypes, int i, int j, int k) {
                    super(entitytypes, i, j, k);
                }
            };
            // Paper end
        """);
        source.replace("after BiomeSettingsMobs/instance", "after BiomeSettingsMobs/call optionalFieldOf", """
                RecordCodecBuilder<BiomeSettingsMobs, Float> recordcodecbuilder = Codec.FLOAT.optionalFieldOf("creature_spawn_probability", 0.1F).forGetter((biomesettingsmobs) -> { // Paper - add type to builder
        """);
        source.replace("before BiomeSettingsMobs/codec", "after BiomeSettingsMobs/logger", """
                // Paper - remove unused vars
        """);
        source.replace("before BiomeSettingsMobs/call getClass", "after BiomeSettingsMobs/call a", """
                return instance.group(recordcodecbuilder, Codec.simpleMap(EnumCreatureType.g, cProxy.b.listOf().promotePartial(SystemUtils.a("Spawn data: ", BiomeSettingsMobs.LOGGER::error)), INamable.a(EnumCreatureType.values())).fieldOf("spawners").forGetter((biomesettingsmobs) -> { // Paper - inline codec, cProxy, LOGGER
        """);
        source.replace("after BiomeSettingsMobs/access e", "before BiomeSettingsMobs/access f", """
                }), Codec.simpleMap(IRegistry.ENTITY_TYPE, bProxy.a, IRegistry.ENTITY_TYPE).fieldOf("spawn_costs").forGetter((biomesettingsmobs) -> { // Paper - decompile error - bProxy
        """);
        source.replace("before BiomeSettingsMobs/a/a", "after BiomeSettingsMobs/a/call of", """
                // Paper start - keep track of data in a pair set to give O(1) contains calls - we have to hook removals incase plugins mess with it
                public static class MobList extends java.util.ArrayList<BiomeSettingsMobs.c> {
                    java.util.Set<BiomeSettingsMobs.c> biomes = new java.util.HashSet<>();

                    @Override
                    public boolean contains(Object o) {
                        return biomes.contains(o);
                    }

                    @Override
                    public boolean add(BiomeSettingsMobs.c BiomeSettingsMobs) {
                        biomes.add(BiomeSettingsMobs);
                        return super.add(BiomeSettingsMobs);
                    }

                    @Override
                    public BiomeSettingsMobs.c remove(int index) {
                        BiomeSettingsMobs.c removed = super.remove(index);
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
                private final Map<EnumCreatureType, List<BiomeSettingsMobs.c>> a = (Map) Stream.of(EnumCreatureType.values()).collect(Maps.toImmutableEnumMap((enumcreaturetype) -> {
        """);
        source.replace("BiomeSettingsMobs/a/call newArrayList", """
                    return new MobList(); // Use MobList instead of ArrayList
        """);
        source.insert("after BiomeSettingsMobs/a/a", """
                // Paper end
        """);
    }
}
