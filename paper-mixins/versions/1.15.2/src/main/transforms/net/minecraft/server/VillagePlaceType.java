package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagePlaceType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillagePlaceType/v", """
            static Set<VillagePlaceType> professionCache; // Paper
        """);
        source.replace("VillagePlaceType/call d", """
                // Paper start
                if (professionCache == null) {
                    professionCache = IRegistry.VILLAGER_PROFESSION.d().map(VillagerProfession::b).collect(Collectors.toSet());
                }
                return professionCache.contains(villageplacetype);
                // Paper end
        """);
        source.replace("head VillagePlaceType/a(String, Set<IBlockData>, int, int)", "tail VillagePlaceType/a(String, Set<IBlockData>, int, int)", """
                return a((VillagePlaceType) IRegistry.POINT_OF_INTEREST_TYPE.a(new MinecraftKey(s), (new VillagePlaceType(s, set, i, j)))); // Paper - decompile error
        """);
        source.replace("head VillagePlaceType/a(String, Set<IBlockData>, int, Predicate<VillagePlaceType>, int)", "tail VillagePlaceType/a(String, Set<IBlockData>, int, Predicate<VillagePlaceType>, int)", """
                return a((VillagePlaceType) IRegistry.POINT_OF_INTEREST_TYPE.a(new MinecraftKey(s), (new VillagePlaceType(s, set, i, predicate, j)))); // Paper - decompile error
        """);
    }
}
