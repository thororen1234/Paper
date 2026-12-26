package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComponentUtils/updateForEntity(CommandSourceStack, Component, Entity, int)/call resolve", """
                    // Paper start - adventure; pass actual vanilla component
                    if (text instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                        text = adventureComponent.deepConverted();
                    }
                    // Paper end - adventure; pass actual vanilla component
        """);
    }
}
