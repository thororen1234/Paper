package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataWorld implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("before AdvancementDataWorld/a(Map<MinecraftKey, JsonElement>, IResourceManager, GameProfilerFiller)/try", """
                    // Spigot start
                    if (org.spigotmc.SpigotConfig.disabledAdvancements != null && (org.spigotmc.SpigotConfig.disabledAdvancements.contains("*") || org.spigotmc.SpigotConfig.disabledAdvancements.contains(minecraftkey.toString()) || org.spigotmc.SpigotConfig.disabledAdvancements.contains(minecraftkey.getNamespace()))) {
                        return;
                    }
                    // Spigot end

        """);
    }
}
