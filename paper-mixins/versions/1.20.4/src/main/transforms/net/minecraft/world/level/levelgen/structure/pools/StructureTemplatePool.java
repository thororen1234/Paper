package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.pools;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplatePool implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head StructureTemplatePool/getRandomTemplate(RandomSource)", """
                //Paper start - Prevent random.nextInt throwing an IllegalArgumentException
                if (this.templates.size() == 0) {
                    return EmptyPoolElement.INSTANCE;
                } else {
        """);
        source.insert("tail StructureTemplatePool/getRandomTemplate(RandomSource)", """
                }
                // Paper end
        """);
    }
}
