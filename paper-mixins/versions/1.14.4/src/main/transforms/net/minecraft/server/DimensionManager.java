package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DimensionManager/OVERWORLD", "before DimensionManager/id", """
            // CraftBukkit start
            public static final DimensionManager OVERWORLD = register("overworld", new DimensionManager(1, "", "", WorldProviderNormal::new, true, null));
            public static final DimensionManager NETHER = register("the_nether", new DimensionManager(0, "_nether", "DIM-1", WorldProviderHell::new, false, null));
            public static final DimensionManager THE_END = register("the_end", new DimensionManager(2, "_end", "DIM1", WorldProviderTheEnd::new, false, null));
            // CraftBukkit end
        """);
        source.replace("before DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean)", "head DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean)", """
            // CraftBukkit - add type
            public DimensionManager(int i, String s, String s1, BiFunction<World, DimensionManager, ? extends WorldProvider> bifunction, boolean flag, DimensionManager type) {
        """);
        source.insert("tail DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean)", """
                this.type = type; // CraftBukkit
        """);
        source.insert("tail DimensionManager", """

            // CraftBukkit start
            private final DimensionManager type;

            public DimensionManager getType() {
                return (type == null) ? this : type;
            }
            // CraftBukkit end
        """);
    }
}
