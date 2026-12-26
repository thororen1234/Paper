package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MutableComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MutableComponent/equals(Object)/block", """
                // Paper start - make AdventureComponent equivalent
                if (object instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                    object = adventureComponent.deepConverted();
                }
                // Paper end - make AdventureComponent equivalent
        """);
    }
}
