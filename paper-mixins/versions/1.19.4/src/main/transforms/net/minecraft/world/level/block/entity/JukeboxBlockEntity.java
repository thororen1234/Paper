package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JukeboxBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before JukeboxBlockEntity/setItem(int, ItemStack)/if", """
                // Paper start
                if (stack.isEmpty()) {
                    this.removeItem(slot, 0);
                    return;
                }
                // Paper end
        """);
    }
}
