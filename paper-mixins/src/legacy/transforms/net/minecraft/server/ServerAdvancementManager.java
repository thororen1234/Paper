package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerAdvancementManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before ServerAdvancementManager/apply(Map<ResourceLocation, Advancement>, ResourceManager, ProfilerFiller)/iterator",
            //?} else {
            /*"before ServerAdvancementManager/apply(Map<ResourceLocation, JsonElement>, ResourceManager, ProfilerFiller)/iterator",
            *///?}
            """
                LOGGER.info("Loaded {} advancements", advancementtree.nodes().size()); // Paper - Improve logging and errors; moved from AdvancementTree#addAll
        """);
    }
}
