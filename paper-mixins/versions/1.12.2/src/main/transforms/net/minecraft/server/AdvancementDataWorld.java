package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataWorld implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AdvancementDataWorld/a(Map<MinecraftKey, Advancement.SerializedAdvancement>)/minecraftkey", """
                                // Spigot start
                                if (org.spigotmc.SpigotConfig.disabledAdvancements != null && (org.spigotmc.SpigotConfig.disabledAdvancements.contains("*") || org.spigotmc.SpigotConfig.disabledAdvancements.contains(minecraftkey.toString()))) {
                                    continue;
                                }
                                // Spigot end
        """);
    }
}
