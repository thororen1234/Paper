package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MutableComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MutableComponent/equals(Object)/equal_to", """
                // Paper start - make AdventureComponent equivalent
                if (o instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                    return this.equals(adventureComponent.deepConverted());
                }
                // Paper end - make AdventureComponent equivalent
        """);
    }
}
