package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementTree implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "AdvancementTree/remove(AdvancementNode)/call info",
            //?} else {
            /*"before AdvancementTree/remove(AdvancementNode)/call info", "before AdvancementTree/remove(AdvancementNode)/call id",
            *///?}
            """
                AdvancementTree.LOGGER.debug("Forgot about advancement {}", advancement.holder()); // Paper - Improve logging and errors
        """);
        source.replace("after AdvancementTree/addAll(Collection<AdvancementHolder>)/while_loop", "tail AdvancementTree/addAll(Collection<AdvancementHolder>)", """

                // AdvancementTree.LOGGER.info("Loaded {} advancements", this.nodes.size()); // CraftBukkit - moved to AdvancementDataWorld#reload // Paper - Improve logging and errors; you say it was moved... but it wasn't :) it should be moved however, since this is called when the API creates an advancement
        """);
    }
}
