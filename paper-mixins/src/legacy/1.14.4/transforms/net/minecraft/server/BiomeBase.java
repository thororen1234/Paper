package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("after BiomeBase/t", "after BiomeBase/v", """
            private final java.util.EnumMap<EnumCreatureType, List<BiomeBase.BiomeMeta>> v = Maps.newEnumMap(EnumCreatureType.class); // Paper
        """);
        //?} else {
        /*source.replace("after BiomeBase/t", "after BiomeBase/u", """
            private final java.util.EnumMap<EnumCreatureType, List<BiomeBase.BiomeMeta>> u = Maps.newEnumMap(EnumCreatureType.class); // Paper
        """);
        *///?}
        source.replace("head BiomeBase/a(BiomeBase)/block", "tail BiomeBase/a(BiomeBase)", """
                return (BiomeBase) BiomeBase.c.fromId(IRegistry.BIOME.a(biomebase)); // Paper - decompile fix
        """);
        //? if >= 1.15.2 {
        source.replace("BiomeBase/<init>(BiomeBase.a)/access v", """
                        this.v.put(enumcreaturetype, new MobList()); // Paper
        """);
        //?} else {
        /*source.replace("BiomeBase/<init>(BiomeBase.a)/access u", """
                        this.u.put(enumcreaturetype, new MobList()); // Paper
        """);
        *///?}
        source.replace("head BiomeBase/b(StructureGenerator<C>)/block", "tail BiomeBase/b(StructureGenerator<C>)", """
                return (C) this.t.get(structuregenerator); // Paper - decompile fix
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after BiomeBase/t()",
            //?} else {
            /*"after BiomeBase/r()",
            *///?}
            """

            // Paper start - keep track of data in a pair set to give O(1) contains calls - we have to hook removals incase plugins mess with it
            public static class MobList extends java.util.ArrayList<BiomeMeta> {
                java.util.Set<BiomeMeta> biomes = new java.util.HashSet<>();

                @Override
                public boolean contains(Object o) {
                    return biomes.contains(o);
                }

                @Override
                public boolean add(BiomeMeta biomeMeta) {
                    biomes.add(biomeMeta);
                    return super.add(biomeMeta);
                }

                @Override
                public BiomeMeta remove(int index) {
                    BiomeMeta removed = super.remove(index);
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
            // Paper end
        """);
    }
}
