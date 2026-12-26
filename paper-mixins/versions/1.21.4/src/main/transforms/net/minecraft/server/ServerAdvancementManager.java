package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerAdvancementManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerAdvancementManager/call of", """
            public Map<ResourceLocation, AdvancementHolder> advancements = new java.util.HashMap<>(); // CraftBukkit - SPIGOT-7734: mutable
        """);
        source.insert("before ServerAdvancementManager/apply(Map<ResourceLocation, Advancement>, ResourceManager, ProfilerFiller)/call validate", """
                    // Spigot start
                    if (org.spigotmc.SpigotConfig.disabledAdvancements != null && (org.spigotmc.SpigotConfig.disabledAdvancements.contains("*") || org.spigotmc.SpigotConfig.disabledAdvancements.contains(resourceLocation.toString()) || org.spigotmc.SpigotConfig.disabledAdvancements.contains(resourceLocation.getNamespace()))) {
                        return;
                    }
                    // Spigot end
        """);
        source.replace("ServerAdvancementManager/apply(Map<ResourceLocation, Advancement>, ResourceManager, ProfilerFiller)/call buildOrThrow", """
                this.advancements = new java.util.HashMap<>(builder.buildOrThrow()); // CraftBukkit - SPIGOT-7734: mutable
        """);
        source.insert("after ServerAdvancementManager/apply(Map<ResourceLocation, Advancement>, ResourceManager, ProfilerFiller)/call addAll", """
                LOGGER.info("Loaded {} advancements", advancementTree.nodes().size()); // Paper - Improve logging and errors; moved from AdvancementTree#addAll
        """);
    }
}
