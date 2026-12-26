package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DimensionManager/OVERWORLD", "before DimensionManager/id", """
            // CraftBukkit start
            public static final DimensionManager OVERWORLD = register("overworld", new DimensionManager(1, "", "", WorldProviderNormal::new, true, GenLayerZoomVoronoiFixed.INSTANCE, null));
            public static final DimensionManager NETHER = register("the_nether", new DimensionManager(0, "_nether", "DIM-1", WorldProviderHell::new, false, GenLayerZoomVoronoiFixed.INSTANCE, null));
            public static final DimensionManager THE_END = register("the_end", new DimensionManager(2, "_end", "DIM1", WorldProviderTheEnd::new, false, GenLayerZoomVoronoiFixed.INSTANCE, null));
            // CraftBukkit end
        """);
        source.insert("before DimensionManager/register(String, DimensionManager)", """
            // Paper start
            public static void unregister(String s, DimensionManager dimensionmanager) {
                if (dimensionmanager == OVERWORLD || dimensionmanager == NETHER || dimensionmanager == THE_END) { return; } // do not unregister the default worlds
                MCUtil.MAIN_EXECUTOR.execute(() -> {
                    RegistryMaterials<DimensionManager> registry = (RegistryMaterials<DimensionManager>) IRegistry.DIMENSION_TYPE;
                    registry.deleteValue(new MinecraftKey(s), dimensionmanager);
                });
            }
            // Paper end
        """);
        source.replace("before DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean, GenLayerZoomer)", "head DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean, GenLayerZoomer)", """
            // CraftBukkit - add type
            public DimensionManager(int i, String s, String s1, BiFunction<World, DimensionManager, ? extends WorldProvider> bifunction, boolean flag, GenLayerZoomer genlayerzoomer, DimensionManager type) {
        """);
        source.insert("tail DimensionManager/<init>(int, String, String, BiFunction<World, DimensionManager, ? extends WorldProvider>, boolean, GenLayerZoomer)", """
                this.type = type; // CraftBukkit
        """);
        source.insert("before DimensionManager/getWorldProvider(World)", """
            public WorldServer world; // Paper - store ref to world this manager is for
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
