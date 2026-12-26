package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructurePlaceSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructurePlaceSettings/palette", """
            public int palette = -1; // CraftBukkit - Set initial value so we know if the palette has been set forcefully
        """);
        source.insert("after StructurePlaceSettings/getRandomPalette(List<StructureTemplate.Palette>, BlockPos)/throw", """
                // CraftBukkit start
                } else if (this.palette >= 0) {
                    if (this.palette >= paletteSize) {
                        throw new IllegalArgumentException("Palette index out of bounds. Got " + this.palette + " where there are only " + paletteSize + " palettes available.");
                    }
                    return palettes.get(this.palette);
                // CraftBukkit end
        """);
    }
}
