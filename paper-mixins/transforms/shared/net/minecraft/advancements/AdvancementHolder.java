package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AdvancementHolder/toString()", """

            // CraftBukkit start
            public final org.bukkit.advancement.Advancement toBukkit() {
                return new org.bukkit.craftbukkit.advancement.CraftAdvancement(this);
            }
            // CraftBukkit end
        """);
    }
}
