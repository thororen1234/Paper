package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Eula implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Eula/saveDefaults()/call store", "before Eula/saveDefaults()/var5", """
                            properties.store(outputStream, "By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula).\\nYou also agree that tacos are tasty, and the best food in the world.");  // Paper - fix lag;
        """);
    }
}
