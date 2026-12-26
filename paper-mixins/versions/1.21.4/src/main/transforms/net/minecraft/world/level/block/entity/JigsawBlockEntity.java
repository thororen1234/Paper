package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JigsawBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("JigsawBlockEntity/generate(ServerLevel, int, boolean)/orThrow", """
                // Paper start - Replace getHolderOrThrow with a null check
                Holder<StructureTemplatePool> orThrow = registry.get(this.pool).orElse(null);
                if (orThrow == null) {
                    return;
                }
                // Paper end - Replace getHolderOrThrow with a null check
        """);
    }
}
