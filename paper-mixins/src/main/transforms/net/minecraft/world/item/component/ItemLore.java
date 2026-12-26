package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemLore implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemLore/addToTooltip(Item.TooltipContext, Consumer<Component>, TooltipFlag, DataComponentGetter)", """
            // Paper start - perf: skip styledLines in equals and hash code
            @Override
            public boolean equals(final Object obj) {
                if (this == obj) return true;
                return obj instanceof ItemLore other && this.lines.equals(other.lines);
            }

            @Override
            public int hashCode() {
                return this.lines.hashCode();
            }
            // Paper end - perf: skip styledLines and hash code

        """);
    }
}
