package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerAdvancementManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before ServerAdvancementManager/<init>(HolderLookup.Provider)/call validate", """
                        // Spigot start
                        Identifier id = advancement.key().identifier();
                        if (org.spigotmc.SpigotConfig.disabledAdvancements != null && (org.spigotmc.SpigotConfig.disabledAdvancements.contains("*") || org.spigotmc.SpigotConfig.disabledAdvancements.contains(id.toString()) || org.spigotmc.SpigotConfig.disabledAdvancements.contains(id.getNamespace()))) {
                            return;
                        }
                        // Spigot end
            """);
        } else {
            source.insert("before ServerAdvancementManager/<init>(HolderLookup.Provider)/call forEach", """
                    final java.util.Set<String> disabledAdvancements = io.papermc.paper.configuration.PaperConfigurationsInitializer.earlyGlobalConfig().advancements.disabled; // Paper - read early, before the global config exists
            """);
            source.insert("before ServerAdvancementManager/<init>(HolderLookup.Provider)/call validate", """
                        // Spigot start
                        Identifier id = advancement.key().identifier();
                        if (disabledAdvancements.contains("*") || disabledAdvancements.contains(id.toString()) || disabledAdvancements.contains(id.getNamespace())) {
                            return;
                        }
                        // Spigot end
            """);
        }
        source.insert("before ServerAdvancementManager/<init>(HolderLookup.Provider)/call repositionNodes", """
                LOGGER.info("Loaded {} advancements", tree.nodes().size()); // Paper - Improve logging and errors; moved from AdvancementTree#addAll
        """);
    }
}
