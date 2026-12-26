package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Advancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Advancements/a(Map<MinecraftKey, Advancement.SerializedAdvancement>)/call info", "tail Advancements/a(Map<MinecraftKey, Advancement.SerializedAdvancement>)", """
                // Advancements.LOGGER.info("Loaded {} advancements", this.advancements.size()); // CraftBukkit - moved to AdvancementDataWorld#reload
        """);
    }
}
