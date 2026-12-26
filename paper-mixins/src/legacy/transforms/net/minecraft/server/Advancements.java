package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Advancements implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Advancements/a(Map<MinecraftKey, Advancement.SerializedAdvancement>)/call info", "tail Advancements/a(Map<MinecraftKey, Advancement.SerializedAdvancement>)",
        //? if >= 1.14.4 {
            """
                // Advancements.LOGGER.info("Loaded {} advancements", this.advancements.size()); // CraftBukkit - moved to AdvancementDataWorld#reload
        """);
        //?} else if >= 1.13.2 {
        /*    """
                // Advancements.a.info("Loaded {} advancements", this.advancements.size()); // CraftBukkit - moved to AdvancementDataWorld#reload
        """);
        *///?} else {
        /*    """
                // Advancements.a.info("Loaded " + this.b.size() + " advancements"); // CraftBukkit - moved to AdvancementDataWorld#reload
        """);
        *///?}
    }
}
