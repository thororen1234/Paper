package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JigsawBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("JigsawBlockEntity/generate(ServerLevel, int, boolean)/call getOrThrow", """
                // Paper start - Replace getHolderOrThrow with a null check
                Holder<StructureTemplatePool> pool = poolRegistry.get(this.pool).orElse(null);
                if (pool == null) {
                    return;
                }
                // Paper end - Replace getHolderOrThrow with a null check
        """);
    }
}
