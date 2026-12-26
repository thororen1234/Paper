package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DisplayInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DisplayInfo/y", """
            public final io.papermc.paper.advancement.AdvancementDisplay paper = new io.papermc.paper.advancement.PaperAdvancementDisplay(this); // Paper - Add more advancement API
        """);
    }
}
