package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCooldowns implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ItemCooldowns/addCooldown(ResourceLocation, int)", """
                // Paper start - Item cooldown events
                this.addCooldown(group, cooldown, true);
            }

            public void addCooldown(ResourceLocation group, int cooldown, boolean callEvent) {
                // Event called in server override
                // Paper end - Item cooldown events
        """);
    }
}
