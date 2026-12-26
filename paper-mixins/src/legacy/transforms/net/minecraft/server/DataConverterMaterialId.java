package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterMaterialId implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DataConverterMaterialId/assignment [238/315]", "after DataConverterMaterialId/assignment [239/315]", """
                DataConverterMaterialId.a[350] = "minecraft:cooked_fish"; // Paper - cooked_fished -> cooked_fish
        """);
    }
}
