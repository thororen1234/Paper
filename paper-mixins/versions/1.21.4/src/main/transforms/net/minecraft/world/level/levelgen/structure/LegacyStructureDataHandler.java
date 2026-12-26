package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyStructureDataHandler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LegacyStructureDataHandler/getLegacyStructureHandler(ResourceKey<Level>, DimensionDataStorage)", "after LegacyStructureDataHandler/getLegacyStructureHandler(ResourceKey<Level>, DimensionDataStorage)/access OVERWORLD", """
            public static LegacyStructureDataHandler getLegacyStructureHandler(ResourceKey<net.minecraft.world.level.dimension.LevelStem> level, @Nullable DimensionDataStorage storage) { // CraftBukkit
                if (level == net.minecraft.world.level.dimension.LevelStem.OVERWORLD) { // CraftBukkit
        """);
        source.replace("LegacyStructureDataHandler/getLegacyStructureHandler(ResourceKey<Level>, DimensionDataStorage)/access NETHER", """
                } else if (level == net.minecraft.world.level.dimension.LevelStem.NETHER) { // CraftBukkit
        """);
        source.replace("LegacyStructureDataHandler/getLegacyStructureHandler(ResourceKey<Level>, DimensionDataStorage)/access END", """
                } else if (level == net.minecraft.world.level.dimension.LevelStem.END) { // CraftBukkit
        """);
    }
}
