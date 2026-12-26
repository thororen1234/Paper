package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JigsawBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("JigsawBlockEntity/generate(ServerLevel, int, boolean)/holder", """
                // Paper start - Replace getHolderOrThrow with a null check
                Holder<StructureTemplatePool> holder = registry.getHolder(this.pool).orElse(null);
                if (holder == null) {
                    return;
                }
                // Paper end - Replace getHolderOrThrow with a null check
        """);
    }
}
