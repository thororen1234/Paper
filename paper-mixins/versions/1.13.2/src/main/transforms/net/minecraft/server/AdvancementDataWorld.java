package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AdvancementDataWorld implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AdvancementDataWorld/c", "after AdvancementDataWorld/type", """
            public static final Gson DESERIALIZER = (new GsonBuilder()).registerTypeHierarchyAdapter(Advancement.SerializedAdvancement.class, (com.google.gson.JsonDeserializer) (jsonelement, type, jsondeserializationcontext) -> {
        """);
        source.insert("after AdvancementDataWorld/b(IResourceManager)/throwable", """
                        // Spigot start
                        if (org.spigotmc.SpigotConfig.disabledAdvancements != null && (org.spigotmc.SpigotConfig.disabledAdvancements.contains("*") || org.spigotmc.SpigotConfig.disabledAdvancements.contains(minecraftkey.toString()))) {
                            continue;
                        }
                        // Spigot end
        """);
    }
}
