package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EULA implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EULA/b()/call store", "before EULA/b()/catch", """
                        properties.store(fileoutputstream, "By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula).\\nYou also agree that tacos are tasty, and the best food in the world.");  // Paper - fix lag);
        """);
    }
}
