package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Convertable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import net.minecraft.world.level.dimension.WorldDimension;
        // CraftBukkit end
        """);
        source.replace("before Convertable/a(Dynamic<T>, DataFixer, int)/iregistry", "after Convertable/a(Dynamic<T>, DataFixer, int)/use DimensionManager", """
                    IRegistry<DimensionManager> iregistry = (IRegistry) ((DataResult<IRegistry<DimensionManager>>) dataresult1).resultOrPartial(SystemUtils.a("Dimension type registry: ", logger1::error)).orElseThrow(() -> { // CraftBukkit - decompile error
        """);
        source.replace("before Convertable/a(Dynamic<T>, DataFixer, int)/iregistry1", "after Convertable/a(Dynamic<T>, DataFixer, int)/use BiomeBase", """
                    IRegistry<BiomeBase> iregistry1 = (IRegistry) ((DataResult<IRegistry<BiomeBase>>) dataresult1).resultOrPartial(SystemUtils.a("Biome registry: ", logger1::error)).orElseThrow(() -> { // CraftBukkit - decompile error
        """);
        source.replace("before Convertable/a(Dynamic<T>, DataFixer, int)/iregistry2", "after Convertable/a(Dynamic<T>, DataFixer, int)/use GeneratorSettingBase", """
                    IRegistry<GeneratorSettingBase> iregistry2 = (IRegistry) ((DataResult<IRegistry<GeneratorSettingBase>>) dataresult1).resultOrPartial(SystemUtils.a("Noise settings registry: ", logger1::error)).orElseThrow(() -> { // CraftBukkit - decompile error
        """);
        source.replace("before Convertable/c(String)", "tail Convertable/c(String)", """
            // CraftBukkit start
            public Convertable.ConversionSession c(String s, ResourceKey<WorldDimension> dimensionType) throws IOException {
                return new Convertable.ConversionSession(s, dimensionType);
        """);
        source.insert("after Convertable/c(String)", """

            public static File getFolder(File file, ResourceKey<WorldDimension> dimensionType) {
                if (dimensionType == WorldDimension.OVERWORLD) {
                    return file;
                } else if (dimensionType == WorldDimension.THE_NETHER) {
                    return new File(file, "DIM-1");
                } else if (dimensionType == WorldDimension.THE_END) {
                    return new File(file, "DIM1");
                } else {
                    return new File(file, "dimensions/" + dimensionType.a().getNamespace() + "/" + dimensionType.a().getKey());
                }
            }
            // CraftBukkit end
        """);
        source.insert("after Convertable/ConversionSession/e", """
                // CraftBukkit start
                private final ResourceKey<WorldDimension> dimensionType;
        """);
        source.replace("before Convertable/ConversionSession/<init>(String)", "head Convertable/ConversionSession/<init>(String)", """
                public ConversionSession(String s, ResourceKey<WorldDimension> dimensionType) throws IOException {
                    this.dimensionType = dimensionType;
                    // CraftBukkit end
        """);
        source.replace("head Convertable/ConversionSession/a(ResourceKey<World>)", "tail Convertable/ConversionSession/a(ResourceKey<World>)", """
                    return getFolder(this.folder.toFile(), this.dimensionType); // CraftBukkit
        """);
    }
}
